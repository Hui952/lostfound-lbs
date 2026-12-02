# 基于LBS的校园失物招领平台（LostFoundLBS）

JavaWeb 毕业/课程设计项目：**Servlet + JDBC + MySQL + JSP + HTML/CSS/JS + Bootstrap**，不依赖 SpringBoot。
仅 Web 端（无小程序/APP/云服务器），本地 **IDEA + Tomcat + MySQL** 运行，图片保存在**本地文件夹**（不用云存储），LBS 由**前端浏览器 Geolocation 获取经纬度 + 后端公式计算距离**。

---

## 一、功能清单

### 用户端
1. 用户注册、登录、修改昵称/头像、修改密码
2. 发布寻物/招领信息：物品分类、上传图片（最多3张）、文字描述、
   浏览器 Geolocation 自动获取经纬度（也可手动填写地点）、
   **在校园生活服务区分布图上点击标记物品位置**、支持匿名发布、填写联系方式
3. 信息列表：按经纬度计算距离就近排序；支持关键词搜索、按寻物/招领筛选、
   按物品分类筛选、按时间排序
4. 帖子详情页：查看图片与内容、**地图标记位置回显**、留言、收藏帖子、**私信 TA**
5. 认领流程：提交认领申请 → 发布人审核 → 确认归还 → 帖子状态切换（待认领 / 已归还）
6. 个人中心：我的发布、我的收藏、我的留言、消息通知（**点击消息可跳转到相关帖子**）、查看公告
7. **私信**：会话列表、一对一对话页、导航未读角标（进入对话自动已读）

### 管理员后台（账号 admin / admin123）
1. 帖子审核（通过/驳回）、删除违规帖子
2. 用户管理：查看用户、禁用/启用账号
3. 物品分类的新增、修改、删除
4. 公告发布、编辑、删除
5. 简单数据统计：总发布数量、成功归还数量、分类分布

---

## 界面预览

| 信息大厅 | 帖子详情 |
| --- | --- |
| ![信息大厅](docs/preview/v4_home.png) | ![帖子详情](docs/preview/v4_detail.png) |

| 信息发布与地图选点 | 站内私信 |
| --- | --- |
| ![发布信息](docs/preview/v4_publish.png) | ![私信对话](docs/preview/v4_chat.png) |

## 二、环境要求

| 软件 | 版本 | 说明 |
|---|---|---|
| JDK | 1.8+ | 项目编译级别为 1.8 |
| IDEA | 任意较新版本（自带 Maven） | 直接 Maven 导入 |
| Tomcat | **8.5 或 9.0**（javax 命名空间） | 如果用 Tomcat 10+ 需改 jakarta，不建议 |
| MySQL | 5.7 或 8.x | 建表脚本兼容两者 |
| 浏览器 | Chrome/Edge | 需允许定位（localhost 默认允许） |

> 本项目使用 `javax.servlet` API（Servlet 4.0），请务必使用 **Tomcat 8.5 / 9.0**，
> 不要用 Tomcat 10（Tomcat 10 使用 jakarta 命名空间会报 ClassNotFoundException）。

---

## 三、部署步骤（5分钟跑通）

### 第 1 步：初始化数据库

用 Navicat / IDEA Database / 命令行执行 `sql/lostfound.sql`：

```bash
mysql -uroot -p < sql/lostfound.sql
```

脚本会自动：创建数据库 `lostfound` → 建 8 张表 → 插入管理员（admin/admin123）、
测试用户（test/123456）、默认分类、默认公告。

默认 7 个分类：**电子数码、证件卡片、书本资料、随身物品、衣物鞋帽、水杯雨伞、其他**，
发布页和首页筛选都配有图标，点一下即可筛选。

### 第 2 步：修改数据库连接与上传目录配置

打开 `src/main/resources/db.properties`，改成你本机的配置：

```properties
db.username=root
db.password=你的MySQL密码
upload.path=D:/lostfound_upload      # 图片保存的本地文件夹（自动创建）
```

### 第 3 步：IDEA 导入项目

1. IDEA 菜单：`File → Open`，选择项目根目录 `D:\LostFoundLBS`；
2. 弹出提示时选择 **Trust Project / 信任项目**；
3. IDEA 自动识别为 Maven 项目（有 `pom.xml`），右下角等待依赖下载完成
   （首次会下载 mysql-connector-java、jstl 等，需要联网，之后可离线）；
4. 若没识别 Maven：右键 `pom.xml → Add as Maven Project`。

### 第 4 步：配置 Tomcat 并启动

1. `Run → Edit Configurations → + → Tomcat Server → Local`；
2. **Application server**：选择你的 Tomcat（如 `D:\Tomcat`，Tomcat 8.5/9）；
3. **Deployment** 页签：`+ → Artifact → LostFoundLBS:war exploded`，
   **Application context** 填 `/`（这样访问地址是 http://localhost:8080/ 不带项目名）；
4. Server 页签确认端口 8080；
5. 点绿色运行按钮启动。

### 第 5 步：访问

- 前台首页：http://localhost:8080/
- 登录页：http://localhost:8080/login.jsp
- 管理后台：用 **admin / admin123** 登录后自动进入数据统计页
  （http://localhost:8080/admin/stats/index）

> 提示：本机已按以上步骤完成端到端验证（注册→登录→发布→审核→带距离列表→
> 认领申请→确认归还→状态切换），可直接运行。

---

## 四、默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 管理员 |
| test | 123456 | 普通用户（测试用） |

---

## 五、项目目录结构

```
LostFoundLBS/
├── pom.xml                          # Maven 配置（依赖 servlet-api/mysql驱动/jstl）
├── sql/
│   └── lostfound.sql                # 建库建表 + 初始数据脚本
├── README.md                        # 本说明
└── src/main/
    ├── java/com/lostfound/
    │   ├── entity/                  # 实体类（8个）：User Post Category Claim
    │   │                            #        Favorite Comment Notice Message
    │   ├── dao/                     # 数据访问层（8个）：含 LBS 距离公式与认领事务
    │   │   ├── UserDao.java         #   用户增删改查
    │   │   ├── PostDao.java         #   帖子列表(距离排序/搜索/筛选)/详情/状态/统计
    │   │   ├── CategoryDao.java     #   分类管理
    │   │   ├── ClaimDao.java        #   认领申请 + 审核事务（多表更新）
    │   │   ├── FavoriteDao.java     #   收藏
    │   │   ├── CommentDao.java      #   留言
    │   │   ├── NoticeDao.java       #   公告
    │   │   └── MessageDao.java      #   消息通知
    │   ├── filter/                  # 过滤器
    │   │   ├── CharacterEncodingFilter.java   # 全局 UTF-8 编码
    │   │   ├── LoginFilter.java               # 登录拦截
    │   │   └── AdminFilter.java               # 管理员权限拦截
    │   ├── servlet/                 # 控制层
    │   │   ├── UserServlet.java     #   注册/登录/退出/改资料/改密码/消息/个人中心
    │   │   ├── PostServlet.java     #   发布/列表/详情/删除/收藏
    │   │   ├── ClaimServlet.java    #   认领申请/审核
    │   │   ├── CommentServlet.java  #   留言
    │   │   ├── NoticeServlet.java   #   公告
    │   │   ├── PicServlet.java      #   本地图片访问
    │   │   └── admin/
    │   │       ├── AdminPostServlet.java      # 帖子审核/删除
    │   │       ├── AdminUserServlet.java      # 用户禁用/启用
    │   │       ├── AdminCategoryServlet.java  # 分类增删改
    │   │       ├── AdminNoticeServlet.java    # 公告增删改
    │   │       └── AdminStatsServlet.java     # 数据统计
    │   └── util/                    # 工具类
    │       ├── DBUtil.java          #   JDBC 连接（读取 db.properties）
    │       ├── PasswordUtil.java    #   MD5 密码加密
    │       ├── PageBean.java        #   分页封装
    │       └── UploadUtil.java      #   图片上传（本地文件夹）
    ├── resources/
    │   └── db.properties            # 数据库连接 + 上传目录配置（需修改）
    └── webapp/
        ├── WEB-INF/web.xml          # 过滤器/欢迎页/Session配置
        ├── common/                  # 公共头尾、分页组件
        │   ├── header.jsp  footer.jsp  pagination.jsp
        ├── static/                  # Bootstrap 5.3 本地资源（离线可用）
        │   ├── css/bootstrap.min.css
        │   └── js/bootstrap.bundle.min.js
        ├── login.jsp  register.jsp          # 登录/注册
        ├── index.jsp                        # 信息大厅（LBS距离排序+筛选）
        ├── publish.jsp                      # 发布信息
        ├── post_detail.jsp                  # 帖子详情（留言/收藏/认领）
        ├── profile.jsp                      # 个人中心
        ├── messages.jsp                     # 消息通知
        ├── notices.jsp                      # 公告列表
        ├── password.jsp                     # 修改密码
        └── admin/                           # 管理后台
            ├── _header.jsp  _footer.jsp     #   后台公共布局
            ├── index.jsp                    #   数据统计
            ├── post_list.jsp                #   帖子审核
            ├── user_list.jsp                #   用户管理
            ├── category_list.jsp            #   分类管理
            └── notice_list.jsp              #   公告管理
```

---

## 六、核心设计说明

### 1. LBS 距离计算（后端公式）

- **发布**：`publish.jsp` 中 `navigator.geolocation.getCurrentPosition()` 获取经纬度，
  存入表单隐藏字段 `lat/lng`，随发布提交入库（`t_post.lat/lng`）；
- **列表排序**：`index.jsp` 同样用 Geolocation 获取当前用户位置，通过 URL 参数
  `userLat/userLng` 传给后端；
- **距离公式**：`PostDao.findPage()` 中的 SQL 使用球面距离公式（R=地球半径6371km）：
  ```sql
  distance = 6371 * ACOS(
      COS(RADIANS(用户纬度)) * COS(RADIANS(帖子纬度)) * COS(RADIANS(帖子经度 - 用户经度))
      + SIN(RADIANS(用户纬度)) * SIN(RADIANS(帖子纬度)))
  ```
  默认按 `distance ASC` 排序；未定位时按发布时间倒序。

### 2. 图片上传（本地文件夹）

- 使用 Servlet 3.0 `Part` API（Tomcat 8+ 内置，无需额外 jar）；
- 文件保存到 `db.properties` 配置的 `upload.path`（如 `D:/lostfound_upload`），
  文件名用 UUID 生成防重名，单图上限 10MB；
- 发布页会在浏览器端自动压缩大于 1.2MB 的图片（最长边 1600px，JPEG），
  因此手机原图也能直接选，不必手动处理；
- 图片通过 `PicServlet`（映射 `/pic/*`）读取本地文件输出，
  并对文件名做白名单校验防路径穿越。

### 3. 帖子状态机

```
0 待审核 ──管理员通过──▶ 1 待认领 ──发布人确认归还──▶ 2 已归还
    │                    ▲
    └──管理员驳回──▶ 4 审核不通过
3 = 已删除（用户/管理员逻辑删除）
```

### 4. 认领流程（多表事务）

```
用户提交认领申请 → 通知发布人（消息）
→ 发布人在详情页审核
→ 通过：申请=已通过 + 帖子=已归还 + 通知申请人（同一事务提交）
→ 拒绝：申请=已拒绝 + 通知申请人
```

---

## 七、常见问题（FAQ）

| 问题 | 解决方法 |
|---|---|
| 访问报 404 / 白屏 | 检查 Deployment 中 Application context 是否为 `/`，Tomcat 是否为 8.5/9 |
| 中文乱码 | 全局过滤器已处理 POST 编码；确认数据库字符集为 utf8mb4 |
| ClassNotFoundException: com.mysql.cj.jdbc.Driver | 检查 Maven 依赖是否下载成功（IDEA 右侧 Maven 面板刷新） |
| Access denied for user 'root' | `db.properties` 中的密码与本地 MySQL 不一致 |
| 定位失败 / 距离显示"未知" | 浏览器需允许定位（localhost 一般默认允许）；Chrome 设置→隐私→位置 |
| 上传大图提示“请填写标题”/ 发布失败 | 已修复：单图上限提升到 10MB，发布页会自动压缩大于 1.2MB 的图片；若仍失败，请把图片压到 10MB 以内再上传 |
| 修改 db.properties 不生效 | 重新 Build（Build → Rebuild Project）并重启 Tomcat |
| Tomcat 10 报错 | 换 Tomcat 8.5 或 9.0（本项目使用 javax 命名空间） |

---

## 八、数据表一览

| 表名 | 说明 | 关键字段 |
|---|---|---|
| t_user | 用户 | username/password(MD5)/nickname/avatar/role/status |
| t_category | 物品分类 | name/sort |
| t_post | 帖子 | type(0寻物1招领)/category_id/image1-3/lat/lng/contact/anonymous/status |
| t_claim | 认领申请 | post_id/applicant_id/message/contact/status |
| t_favorite | 收藏 | user_id+post_id 唯一 |
| t_comment | 留言 | post_id/user_id/content |
| t_notice | 公告 | title/content |
| t_message | 消息通知 | user_id/type/title/content/is_read |

> 密码使用 MD5 存储（课程项目简化方案，生产建议换 BCrypt）。

## 九、开源协议

本项目基于 [MIT License](LICENSE) 开源，可自由使用、修改与分发，保留版权声明即可。
