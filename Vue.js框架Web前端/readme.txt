文件夹说明
本文件夹包含前端源代码，基于Vue.js框架开发。该前端提供友好的用户界面，实现课表查询、排课管理、教师/学生信息管理等功能，并与Spring Boot后端和Flask算法服务进行交互。
主要文件及目录说明
顶层目录
src/: 源代码目录，包含所有前端Vue组件、路由、状态管理等代码
node_modules/: Node.js依赖包目录，存放项目所需的第三方库
package.json: 项目配置文件，定义项目依赖、脚本命令和元数据
package-lock.json: 依赖版本锁定文件，确保安装的依赖版本一致性
vite.config.js: Vite构建工具配置文件，设置开发服务器、构建选项等
index.html: 应用入口HTML文件，包含根DOM元素和初始化脚本
src目录结构
api/: API模块目录，包含与后端通信的接口定义
auth.js: 认证相关API
teacher.js: 教师相关API
student.js: 学生相关API
course.js: 课程相关API
classroom.js: 教室相关API
scheduling.js: 排课相关API
assets/: 静态资源目录，存放图片、字体等资源
components/: 可复用组件目录
layout/: 布局相关组件
scheduling/: 排课相关组件
TimeMatrix.vue: 时间矩阵组件
AppHeader.vue: 应用头部组件
AppSidebar.vue: 应用侧边栏组件
config/: 配置文件目录，包含环境变量和全局配置
router/: Vue Router路由配置
store/: Vuex状态管理
utils/: 工具函数目录
views/: 页面视图组件
Dashboard/: 仪表盘相关视图
Teacher/: 教师相关视图
Student/: 学生相关视图
Management/: 管理相关视图
Scheduling/: 排课相关视图
App.vue: 根组件
main.js: 应用入口文件，初始化Vue实例和插件
技术栈
Vue.js 3.x: 渐进式JavaScript框架
Vue Router: 路由管理
Vuex: 状态管理
Element Plus: UI组件库
Axios: HTTP客户端
Vite: 构建工具