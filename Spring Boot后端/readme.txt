文件夹说明
本文件夹包含SMARTCA-Plus智能排课系统的Spring Boot后端源码及相关配置文件。该后端负责处理前端请求、管理数据库交互、提供RESTful API接口，以及与Flask算法服务进行通信。
主要文件及目录说明
顶层目录
springstart/: Spring Boot项目主目录，包含所有源代码和配置
.idea/: IntelliJ IDEA项目配置文件夹，用于开发环境配置
springstart目录结构
src/: 源代码目录
main/java/com/itheima/springstart/schedule/: 主要代码包
controller/: 控制器类，处理前端请求并返回响应
service/: 服务层类，实现业务逻辑
repository/: 数据访问层，与数据库交互
model/: 数据模型类，定义实体对象
config/: 配置类，包含系统配置和安全设置
common/: 公共工具类和常量定义
dao/: 数据访问对象，提供数据库操作接口
SpringstartApplication.java: 应用程序入口类
main/resources/: 资源文件目录
application.properties: 应用程序主配置文件
static/: 静态资源文件
templates/: 模板文件
sql/: 数据库初始化脚本
pom.xml: Maven项目配置文件，定义项目依赖和构建配置
mvnw和mvnw.cmd: Maven包装器脚本，用于在没有安装Maven的环境中构建项目
.gitignore: Git版本控制忽略文件配置
HELP.md: Spring Boot项目帮助文档
target/: 构建输出目录，包含编译后的类文件和可执行JAR包
API接口说明
系统提供以下主要API接口组：
用户管理接口：用户注册、登录、权限管理
课程管理接口：课程信息的CRUD操作
教师管理接口：教师信息管理和查询
学生管理接口：学生信息管理和班级关联
教室管理接口：教室和教学楼信息管理
排课接口：与排课算法交互，管理排课任务
课表查询接口：获取不同维度的课表数据
技术栈
Spring Boot 2.7.x：应用程序框架
Spring Data JPA：数据访问层框架
Spring Security：安全框架
MySQL：关系型数据库
Lombok：简化Java代码
Maven：项目管理工具
系统配置
主要配置参数位于application.properties文件中，包括：
数据库连接配置
服务器端口设置
日志级别配置
跨域请求设置