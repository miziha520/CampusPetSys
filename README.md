# CampusPetSys

基于图像识别的校园流浪动物管理系统。系统面向校园流浪猫等动物的规范化管理，支持用户随手拍上传动物图片，系统识别或匹配动物档案；如果没有匹配到已有动物，则自动建立新档案，并记录发现位置，用于后续形成活动轨迹。

## 技术栈

- Java 17
- Spring Boot 3
- Spring Security + JWT
- MyBatis-Plus
- MySQL
- SpringDoc OpenAPI / Swagger UI
- Vue 3 + Vite + Pinia + Element Plus

## 核心功能

- 用户注册、登录、JWT 鉴权
- 动物档案管理
- 随手拍动物识别与自动建档
- 图片上传与本地静态资源访问
- 领养申请与管理员审核
- 重复领养申请限制
- 猫舍维护信息管理
- 动物动态发布
- 基于动态位置记录生成动物活动轨迹
- 前端用户端与管理员端页面
- 总览仪表盘
- 个人中心：修改用户名、昵称、头像、电话、实名信息和密码
- 管理员用户管理：启用/禁用用户、重置密码、实名审核
- 识别记录：保存随手拍识别、档案图片识别和封面识别历史

## 图像识别说明

当前版本已经打通“随手拍识别”业务流程，但图像识别算法使用的是课程设计阶段的占位实现：

```text
上传图片
-> 计算图片 SHA-256
-> 与 animal_archive.feature_vector 匹配
-> 匹配到则返回已有动物档案
-> 未匹配到则自动创建新动物档案
```

也就是说，同一张图片再次上传可以匹配到已有动物。项目已接入第三方云视觉接口方案，当前支持百度智能云动物识别。启用后，系统会调用云接口返回动物标签和置信度，并在识别结果和新建档案描述中展示。

注意：通用云动物识别通常只能判断“猫、犬、品种”等类别，不等同于“同一只动物个体识别”。所以系统仍保留 SHA-256 作为同一图片的精确匹配依据，避免把不同动物误匹配到同一个档案。

系统会保存识别记录，记录内容包括识别来源、图片、动物档案、匹配状态、云识别标签、置信度和识别时间。管理员可以查看全部识别记录，普通用户只能查看自己的识别记录。

启用百度智能云动物识别：

```powershell
$env:CLOUD_RECOGNITION_ENABLED="true"
$env:CLOUD_RECOGNITION_PROVIDER="baidu"
$env:BAIDU_CLOUD_API_KEY="你的百度智能云API Key"
$env:BAIDU_CLOUD_SECRET_KEY="你的百度智能云Secret Key"
```

## 项目结构

```text
src/main/java/com/campus/campuspetsys
├── config        配置类，如 Security、Swagger、MyBatis-Plus、静态资源映射
├── constant      业务常量
├── controller    REST 接口
├── dto           请求和响应 DTO
├── entity        数据库实体
├── filter        JWT 过滤器
├── handler       全局异常和权限异常处理
├── mapper        MyBatis-Plus Mapper
├── service       业务接口
├── service/impl  业务实现
└── utils         JWT、文件上传、统一返回工具

frontend
├── src/api       前端接口封装
├── src/router    路由与权限守卫
├── src/stores    Pinia 用户状态
├── src/views     页面
└── src/styles    全局样式
```

## 数据库初始化

数据库初始化脚本位于：

```text
docs/sql/init.sql
```

如果之前在源码乱码状态下创建过动物或猫舍数据，可以执行下面的修复脚本，把旧数据里的乱码状态改回正常中文：

```text
docs/sql/repair_encoding_data.sql
```

执行脚本后会创建：

- `campus_stray_animal` 数据库
- `user` 用户表
- `animal_archive` 动物档案表
- `adoption_application` 领养申请表
- `moment` 动物动态表
- `cat_house` 猫舍表
- `recognition_record` 识别记录表

如果已经创建过旧版数据库，需要按实际情况执行升级脚本：

```text
docs/sql/add_user_profile_fields.sql
docs/sql/add_real_name_review_fields.sql
docs/sql/add_recognition_record.sql
```

说明：

- 如果还没有执行过个人中心字段升级，执行 `add_user_profile_fields.sql`。
- 如果已经执行过旧版个人中心字段升级，只需要再执行 `add_real_name_review_fields.sql`。
- 识别记录功能需要执行 `add_recognition_record.sql`。

## 后端启动

后端配置文件位于：

```text
src/main/resources/application.yml
```

项目不会在配置文件中保存真实数据库密码和 JWT 密钥。启动前需要设置环境变量：

```powershell
$env:DB_PASSWORD="你的数据库密码"
$env:JWT_SECRET="至少32位的JWT密钥字符串"
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

Swagger 地址：

```text
http://localhost:8080/swagger-ui/index.html
```

## 前端启动

前端项目位于：

```text
frontend
```

首次运行安装依赖：

```bash
cd frontend
npm install
```

启动开发服务：

```bash
npm run dev
```

前端默认访问地址：

```text
http://localhost:5173
```

Vite 已配置代理，前端请求 `/api/**` 和 `/uploads/**` 会转发到后端 `http://localhost:8080`。

## 前端页面

- `/dashboard`：系统总览
- `/animals`：动物档案
- `/animals/{id}`：动物详情
- `/recognize`：随手拍识别
- `/recognitions`：识别记录
- `/houses`：猫舍维护
- `/applications`：我的申请
- `/profile`：个人中心
- `/admin/reviews`：领养审核
- `/admin/users`：用户管理

## Swagger 测试流程

1. 注册用户：`POST /api/auth/register`
2. 登录获取 token：`POST /api/auth/login`
3. 点击 Swagger 页面右上角 `Authorize`，填入登录返回的 token
4. 测试随手拍识别：`POST /api/animal/recognize`
5. 查看识别记录：`GET /api/recognition/list`
6. 查看动物活动轨迹：`GET /api/moment/trajectory/{animalId}`
7. 普通用户提交领养申请：`POST /api/adoption/apply`
8. 管理员审核领养申请：`PUT /api/adoption/review`
9. 查看或修改个人资料：`GET /api/user/profile`、`PUT /api/user/profile`
10. 管理员用户管理：`GET /api/admin/users`

## 课程设计文档

项目已补充课程设计和演示测试材料：

```text
docs/course-design.md
docs/manual-test-plan.md
docs/development-cost-and-limitations.md
```

其中 `course-design.md` 用于整理系统背景、架构、功能模块和数据库设计；`manual-test-plan.md` 用于演示前按步骤检查功能并准备截图；`development-cost-and-limitations.md` 用于记录开发成本、未实现功能和项目不足说明。

管理员账号可以先通过注册接口创建普通用户，再在数据库中修改角色：

```sql
UPDATE `user`
SET role = 'admin'
WHERE username = 'admin001';
```

## 文件上传

上传路径配置：

```yaml
file:
  upload:
    path: ./uploads/
```

本地开发时，图片通常会保存到：

```text
项目目录/uploads/
```

图片访问路径示例：

```text
http://localhost:8080/uploads/animal/xxx.jpg
```

## 后续可扩展方向

- 接入支持自定义图片库或相似图片搜索的云视觉服务，实现同一只动物的个体级匹配
- 增加动物轨迹地图展示
- 增加动物健康记录、绝育记录、疫苗记录
- 增加志愿者投喂和巡查记录
- 增加领养申请详情页和审核流程日志
- 增加接口自动化测试
- 增加上传图片清理和文件管理
