package com.example.spring_seatreservation.Bean;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户给管理员的留言（管理员可回复）
 */
@Data
public class UserInbox implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long fromUserId;
    private String title;
    private String content;
    /** 0-待回复，1-已回复 */
    private Integer status;
    private String replyContent;
    private LocalDateTime repliedAt;
    private Long repliedBy;
    private LocalDateTime createTime;

    /** 关联：发件人用户名（查询时 JOIN） */
    private String fromUserName;
}
