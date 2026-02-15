# 二维码签到功能 - 演示指南

## 📱 功能说明

二维码签到功能提供了两种方式：
1. **URL格式**（推荐）：二维码内容是URL，微信扫描后直接打开签到页面
2. **文本格式**：二维码内容是文本，需要前端页面解析

---

## 🎯 演示流程（推荐方案）

### 第一步：生成二维码
1. 用户登录系统
2. 进入"我的预约"页面
3. 找到需要签到的预约记录
4. 点击"生成签到二维码"按钮
5. **前端显示二维码图片**（Base64格式，直接显示）

### 第二步：扫描二维码
1. 打开手机微信
2. 使用微信扫一扫功能
3. 扫描电脑屏幕上显示的二维码
4. **微信会自动打开URL**（例如：`http://localhost:8080/checkin?code=CHECKIN:123:...`）

### 第三步：完成签到
1. 前端签到页面自动解析URL参数中的code
2. 调用后端接口：`POST /reservation/checkin/qrcode?qrCodeContent=xxx`
3. 显示签到成功提示

---

## 💻 前端需要实现

### 1. 生成二维码页面（PC端）

```vue
<template>
  <div class="qr-code-modal">
    <h3>签到二维码</h3>
    <div class="qr-image">
      <img :src="qrCodeImage" alt="签到二维码" />
    </div>
    <p>请使用微信扫描二维码完成签到</p>
    <p class="expire-tip">二维码有效期：30分钟</p>
  </div>
</template>

<script>
export default {
  data() {
    return {
      qrCodeImage: '' // Base64图片
    }
  },
  methods: {
    async generateQrCode(recordId) {
      const res = await this.$api.get(`/reservation/checkin/qrcode?recordId=${recordId}`);
      if (res.code === 200) {
        this.qrCodeImage = res.data.qrCodeImage; // 直接显示
        // res.data.qrUrl 是URL格式，用于生成二维码
      }
    }
  }
}
</script>
```

### 2. 签到页面（移动端/PC端都可以）

**路由：** `/checkin?code=CHECKIN:123:456:signature`

```vue
<template>
  <div class="checkin-page">
    <div v-if="checking">
      <p>正在验证二维码...</p>
    </div>
    <div v-else-if="success">
      <h2>✅ 签到成功！</h2>
      <p>座位：{{ seatInfo }}</p>
      <p>签到时间：{{ checkInTime }}</p>
    </div>
    <div v-else-if="error">
      <h2>❌ 签到失败</h2>
      <p>{{ errorMessage }}</p>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      checking: true,
      success: false,
      error: false,
      errorMessage: '',
      seatInfo: '',
      checkInTime: ''
    }
  },
  mounted() {
    // 从URL参数获取code
    const code = this.$route.query.code;
    if (code) {
      this.checkInByQrCode(code);
    } else {
      this.error = true;
      this.errorMessage = '无效的二维码';
    }
  },
  methods: {
    async checkInByQrCode(qrCodeContent) {
      try {
        // 需要先登录获取Token
        const token = localStorage.getItem('token');
        if (!token) {
          // 如果没有Token，可以跳转到登录页，或者使用特殊接口
          this.error = true;
          this.errorMessage = '请先登录';
          return;
        }

        const res = await this.$api.post(
          `/reservation/checkin/qrcode?qrCodeContent=${qrCodeContent}`,
          null,
          {
            headers: {
              'Authorization': `Bearer ${token}`
            }
          }
        );

        if (res.code === 200) {
          this.success = true;
          this.checkInTime = res.data.checkInTime;
        } else {
          this.error = true;
          this.errorMessage = res.msg || '签到失败';
        }
      } catch (e) {
        this.error = true;
        this.errorMessage = e.message || '网络错误';
      } finally {
        this.checking = false;
      }
    }
  }
}
</script>
```

---

## 🔧 配置说明

### 后端配置（application.yaml）

```yaml
# 前端基础URL（二维码中的URL前缀）
frontend:
  base-url: http://localhost:8080  # 开发环境
  # base-url: https://your-domain.com  # 生产环境
```

### 前端路由配置

```javascript
// Vue Router
{
  path: '/checkin',
  name: 'CheckIn',
  component: () => import('@/views/CheckIn.vue')
}
```

---

## 📱 演示时的操作步骤

### 准备阶段：
1. ✅ 启动后端服务（端口9003）
2. ✅ 启动前端服务（端口8080）
3. ✅ 创建一个测试预约（预约时间设置为演示时间）

### 演示阶段：

**步骤1：生成二维码**
```
1. 打开浏览器，访问前端系统
2. 登录账号
3. 进入"我的预约"页面
4. 找到需要签到的预约
5. 点击"生成签到二维码"
6. 页面显示二维码图片（大一点，方便扫描）
```

**步骤2：扫描二维码**
```
1. 打开手机微信
2. 点击右上角"+" → "扫一扫"
3. 扫描电脑屏幕上的二维码
4. 微信会自动打开URL（http://localhost:8080/checkin?code=...）
```

**步骤3：完成签到**
```
1. 前端页面自动解析二维码内容
2. 调用后端签到接口
3. 显示"签到成功"提示
4. 返回预约列表，可以看到"已签到"状态
```

---

## 🎤 演示时的说辞

### 开场：
"我们的签到系统采用了二维码验证机制，用户可以通过扫描二维码完成签到，既保证了安全性，又提升了用户体验。"

### 演示过程：
1. **生成二维码**："用户在预约列表中点击生成二维码按钮，系统会生成一个包含预约信息和签名的二维码"
2. **扫描二维码**："用户使用微信扫描二维码，微信会自动打开我们的签到页面"
3. **完成签到**："页面自动解析二维码内容，验证签名和时间戳，调用后端接口完成签到"

### 技术亮点：
- ✅ **二维码生成**：使用ZXing库生成二维码
- ✅ **安全验证**：MD5签名防止二维码被篡改
- ✅ **时效性**：30分钟有效期，防止二维码被长期使用
- ✅ **用户体验**：微信扫描即可，无需安装APP

---

## ⚠️ 注意事项

### 1. 网络问题
- 演示时，手机和电脑需要在同一网络（或使用内网穿透）
- 如果手机无法访问 `localhost:8080`，可以使用：
  - 内网IP：`http://192.168.x.x:8080`
  - 或者使用内网穿透工具（如ngrok）

### 2. Token问题
- 二维码签到页面需要Token
- 可以：
  - 方案A：在URL中传递Token（不安全，仅演示用）
  - 方案B：扫码后跳转到登录页，登录后再签到
  - 方案C：使用特殊的免Token接口（仅用于二维码签到）

### 3. 跨域问题
- 确保后端配置了CORS
- 前端请求需要携带Token

---

## 🚀 快速测试

### 测试步骤：
1. 启动后端：`mvn spring-boot:run`
2. 访问Swagger：`http://localhost:9003/doc.html`
3. 登录获取Token
4. 调用接口：`GET /reservation/checkin/qrcode?recordId=1`
5. 复制返回的 `qrUrl`
6. 在浏览器中打开这个URL（模拟微信扫描）
7. 前端页面调用签到接口完成签到

---

## 📝 总结

**是的，你的理解完全正确！**

1. ✅ 前端生成二维码（显示在页面上）
2. ✅ 手机微信扫一扫扫描二维码
3. ✅ 微信打开URL（签到页面）
4. ✅ 页面自动完成签到
5. ✅ 显示签到成功

这样演示给老师看，既直观又有技术含量！🎉



































































