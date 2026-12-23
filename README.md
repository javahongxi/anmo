# anmo

往约（上门按摩 O2O）复刻项目。多模块 Maven 工程：

| 模块 | 说明 | 端口 | 状态 |
| --- | --- | --- | --- |
| `anmo-user` | 用户端服务：LBS 附近技师、技师在线/可约时段、订单状态机、Mock 支付、评价评分 | 8080 | 一期 MVP |
| `anmo-massagist` | 技师端服务：入驻、接单、收益（骨架预留） | 8082 | 二期 |
| `anmo-admin` | 管理后台：技师审核、订单运营（骨架预留） | 8081 | 二期 |

## 技术栈

Java 21 / Spring Boot 3.4 / MyBatis-Plus / MySQL 8+（Flyway 管理 schema 与种子数据）/ JWT / springdoc-openapi。
一期仅依赖 MySQL，支付为 Mock 渠道（`anmo.payment.channel=mock`）。

## 快速开始

1. 建库：`CREATE DATABASE IF NOT EXISTS anmo DEFAULT CHARSET utf8mb4;`
2. 注入凭据（环境变量，见 `anmo-user/src/main/resources/application.yml`）：

```bash
export ANMO_DB_USER=root
export ANMO_DB_PASSWORD=<你的本地MySQL密码>
```

3. 启动（Flyway 自动建表并灌入种子数据：4 位技师、服务、今明两天可约时段、演示用户）：

```bash
mvn -pl anmo-user spring-boot:run
```

4. 接口文档：<http://localhost:8080/swagger-ui.html>

## 核心链路（curl 示例）

```bash
BASE=http://localhost:8080/api/v1

# 1. 登录（Mock 验证码固定 123456，演示用户 13800000000）
curl -X POST $BASE/auth/sms-code -H 'Content-Type: application/json' -d '{"phone":"13800000000"}'
TOKEN=$(curl -s -X POST $BASE/auth/login -H 'Content-Type: application/json' \
  -d '{"phone":"13800000000","code":"123456"}' | jq -r .data.token)
AUTH="Authorization: Bearer $TOKEN"

# 2. 附近技师（种子地址：仓溢绿苑 30.274,120.023）
curl -s "$BASE/technicians/nearby?lat=30.274&lng=120.023&radius=5000"

# 3. 下单（自动预约最早可用时段）
curl -s -X POST $BASE/orders -H "$AUTH" -H 'Content-Type: application/json' \
  -d '{"technicianId":1,"serviceId":1,"addressId":1}' | tee /tmp/order.json
OID=$(jq -r .data.id /tmp/order.json)

# 4. 支付（auto-callback 开启时直接回调转 PAID）
curl -s -X POST $BASE/orders/$OID/pay -H "$AUTH"

# 5. 完成服务（一期模拟技师端）→ 评价
curl -s -X POST $BASE/orders/$OID/complete -H "$AUTH"
curl -s -X POST $BASE/orders/$OID/review -H "$AUTH" -H 'Content-Type: application/json' \
  -d '{"star":5,"content":"手法很好"}'
```

## 订单状态机

```
PENDING_PAYMENT ──支付成功──> PAID ──完成服务──> COMPLETED ──评价──> REVIEWED
      │
      └──取消──> CANCELLED          PAID ──退款(预留)──> REFUNDING ──> REFUNDED
```

## 一期边界

- 已含：LBS 附近技师、技师详情/可约时段、订单、Mock 支付、评价评分聚合。
- 未含（二期）：客户端 App、技师端/管理端业务、优惠券/会员/邀请、真实支付、退款、IM、技师实时在线心跳。
