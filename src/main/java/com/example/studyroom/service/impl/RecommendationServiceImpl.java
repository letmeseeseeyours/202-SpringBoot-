package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.dto.SlotRecommendationDTO;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 预约时段推荐服务实现：个性化（近7天最常预约时段）优先，无历史则推荐当日空位最多时段。
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {

    private static final int RECENT_DAYS = 7;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 系统预定义时段（与前端一致），用于统计空位与兜底推荐 */
    private static final List<SlotDef> PREDEFINED_SLOTS = Arrays.asList(
            new SlotDef("08:00", "12:00"),
            new SlotDef("14:00", "18:00"),
            new SlotDef("19:00", "22:00")
    );

    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private SeatMapper seatMapper;

    @Override
    public SlotRecommendationDTO getSlotRecommendation(Long userId, String date) {
        SlotRecommendationDTO dto = new SlotRecommendationDTO();
        dto.setFull(false);
        dto.setFreeCount(0);

        if (!StringUtils.hasText(date)) {
            dto.setType("global");
            dto.setMessage("推荐服务暂时不可用，请手动选择时段");
            return dto;
        }

        LocalDate day;
        try {
            day = LocalDate.parse(date, DATE_FMT);
        } catch (Exception e) {
            dto.setType("global");
            dto.setMessage("推荐服务暂时不可用，请手动选择时段");
            return dto;
        }

        Map<SlotDef, Integer> freeCountBySlot = new LinkedHashMap<>();
        for (SlotDef slot : PREDEFINED_SLOTS) {
            LocalDateTime start = day.atTime(parseHourMin(slot.start), parseMin(slot.start));
            LocalDateTime end = day.atTime(parseHourMin(slot.end), parseMin(slot.end));
            int count = seatMapper.countAvailableSeats(null, null, null, null, null, start, end);
            freeCountBySlot.put(slot, count);
        }

        SlotDef bestSlot = null;
        int bestFree = -1;
        for (Map.Entry<SlotDef, Integer> e : freeCountBySlot.entrySet()) {
            if (e.getValue() > bestFree) {
                bestFree = e.getValue();
                bestSlot = e.getKey();
            }
        }

        if (userId != null) {
            LocalDateTime since = LocalDateTime.now().minusDays(RECENT_DAYS);
            Map<String, Object> row = reservationMapper.selectUserFrequentTimeSlot(userId, since);
            if (row != null && row.get("slot_start") != null && row.get("slot_end") != null) {
                String startStr = String.valueOf(row.get("slot_start"));
                String endStr = String.valueOf(row.get("slot_end"));
                SlotDef userSlot = new SlotDef(normalizeTime(startStr), normalizeTime(endStr));
                int userSlotFree = freeCountForSlotOnDay(day, userSlot);
                String userSlotLabel = userSlot.start + "-" + userSlot.end;

                if (userSlotFree > 0) {
                    dto.setType("personalized");
                    dto.setMessage("你常在【" + userSlotLabel + "】预约座位，该时段当前有" + userSlotFree + "个空位");
                    dto.setSlot(toSlotTime(userSlot));
                    dto.setFreeCount(userSlotFree);
                    return dto;
                }

                if (bestFree > 0 && bestSlot != null) {
                    dto.setType("personalized");
                    dto.setMessage("你常选的【" + userSlotLabel + "】时段已约满，为你推荐同天【" + bestSlot.start + "-" + bestSlot.end + "】时段（有" + bestFree + "个空位）");
                    dto.setSlot(toSlotTime(bestSlot));
                    dto.setFreeCount(bestFree);
                    return dto;
                }

                dto.setType("personalized");
                dto.setMessage("你常选的【" + userSlotLabel + "】时段已约满，今日自习室已约满，建议预约明日时段");
                dto.setFull(true);
                return dto;
            }
        }

        if (bestFree > 0 && bestSlot != null) {
            dto.setType("global");
            dto.setMessage("当前【" + bestSlot.start + "-" + bestSlot.end + "】时段空位最多（" + bestFree + "个），是否推荐预约？");
            dto.setSlot(toSlotTime(bestSlot));
            dto.setFreeCount(bestFree);
            return dto;
        }

        dto.setType("global");
        dto.setMessage("今日自习室已约满，建议预约明日时段");
        dto.setFull(true);
        return dto;
    }

    private int freeCountForSlotOnDay(LocalDate day, SlotDef slot) {
        LocalDateTime start = day.atTime(parseHourMin(slot.start), parseMin(slot.start));
        LocalDateTime end = day.atTime(parseHourMin(slot.end), parseMin(slot.end));
        return seatMapper.countAvailableSeats(null, null, null, null, null, start, end);
    }

    private static int parseHourMin(String hm) {
        int colon = hm.indexOf(':');
        if (colon <= 0) return 0;
        return Integer.parseInt(hm.substring(0, colon), 10);
    }

    private static int parseMin(String hm) {
        int colon = hm.indexOf(':');
        if (colon < 0 || colon == hm.length() - 1) return 0;
        return Integer.parseInt(hm.substring(colon + 1), 10);
    }

    private static String normalizeTime(String t) {
        if (t == null) return "00:00";
        t = t.trim();
        if (t.length() == 4 && t.indexOf(':') < 0) {
            return t.substring(0, 2) + ":" + t.substring(2);
        }
        return t.length() >= 5 ? t.substring(0, 5) : t;
    }

    private static SlotRecommendationDTO.SlotTime toSlotTime(SlotDef s) {
        SlotRecommendationDTO.SlotTime st = new SlotRecommendationDTO.SlotTime();
        st.setStartTime(s.start + ":00");
        st.setEndTime(s.end + ":00");
        st.setLabel(s.start + "-" + s.end);
        return st;
    }

    private static class SlotDef {
        final String start;
        final String end;

        SlotDef(String start, String end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            SlotDef slotDef = (SlotDef) o;
            return Objects.equals(start, slotDef.start) && Objects.equals(end, slotDef.end);
        }

        @Override
        public int hashCode() {
            return Objects.hash(start, end);
        }
    }
}
