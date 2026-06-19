/*
 Navicat Premium Dump SQL

 Source Server         : litao
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : litao_blog

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 18/06/2026 12:00:25
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for blog_article
-- ----------------------------
DROP TABLE IF EXISTS `blog_article`;
CREATE TABLE `blog_article`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `article_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文章标题',
  `author_id` int NULL DEFAULT NULL COMMENT '作者id',
  `category_id` int NULL DEFAULT NULL COMMENT '分类id',
  `article_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '文章内容',
  `article_cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文章背景图',
  `is_top` int NULL DEFAULT NULL COMMENT '是否顶置1顶置,2取消顶置',
  `status` int NULL DEFAULT NULL COMMENT '文章状态  1 公开 2 私密 3 草稿箱',
  `type` int NULL DEFAULT NULL COMMENT '文章类型 1 原创 2 转载 3 翻译',
  `origin_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '原文链接 是转载或翻译的情况下提供',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `article_description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文章描述',
  `view_times` int NULL DEFAULT NULL COMMENT '访问次数',
  `thumbs_up_times` int NULL DEFAULT NULL COMMENT '文章点赞次数',
  `reading_duration` double NULL DEFAULT NULL COMMENT '文章阅览时长',
  `article_order` int NULL DEFAULT NULL COMMENT '排序 1 最大 往后越小 用于置顶文章的排序',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_time`(`status` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_article
-- ----------------------------
INSERT INTO `blog_article` VALUES (18, '博客开发记录......持续更新', 1, 10, '<h1 style=\"text-align: start;\">最近想做的 ❎</h1><ol><li style=\"text-align: start;\">三方登录</li><li style=\"text-align: start;\">组件代码优化</li></ol><ul><li style=\"text-align: start;\">上传图片组件 增加判断是否应该上传图片的判断 从而达到组件自动上传未上传的图片 直接返回排好序的图片url 降低使用心智负担 之前没写是因为懒</li><li style=\"text-align: start;\">评论组件 优化代码逻辑 把所有的状态管理放在父组件 或者是抽离公共状态管理js 推崇数据单向流动 减少数据双向流动 降低心智负担 音乐播放器的逻辑也应该单独写 然后把应该缓存的数据存到pinia 之前为了方便直接写到了 pinia中 导致迁移音乐组件必须要使用pinia</li><li style=\"text-align: start;\">图片加载指令 优化</li></ul><ol><li style=\"text-align: start;\">优化博客整体布局 博客应该是一个展示文档的网站 当前主题的文档展示部分单个文章太大了 看不到其他文章 背景色也应该不要渐变色 影响阅读</li><li style=\"text-align: start;\">登录注册页面应该做成弹窗 比较友好</li><li style=\"text-align: start;\">由于单页面应用的seo太差 博客前台后续希望能增加Nuxt版</li><li style=\"text-align: start;\">这个博客其实更注重的是前端的内容 所以后端的那些权限管理、系统监控做的相对简单 后续如果想做了就会去做那些方面的内容 目前比较侧重于前端</li></ol><h1 style=\"text-align: start;\">最近在干啥 2024/4/2</h1><p style=\"text-align: start;\">最近在刷算法、看一些vue、微前端、面试的一些书籍 所以没有花很多时间去优化博客 个人想写出好的项目 对项目进行优化 一定是需要丰富的知识作为基础的 多看看这些书籍 我们可以知道代码怎么去设计、优化是合理的</p><h1 style=\"text-align: start;\">最近完成的 24/03/26 ✅</h1><p style=\"text-align: start;\">不知不觉 博客已经运行一年了 服务器也快到期了 续费也续费不起 今天买了一个相同配置的阿里云ECS云服务器 花了两三个把博客迁移过去了 主要花时间的点就是minio的迁移 我是在服务器里找到了minio存储文件的地方 然后把文件整体迁移过去的 不然那么多图片还真不知道咋迁移</p><p style=\"text-align: start;\">最近在刷面试、算法、看vue/微前端相关的书籍 提升自己 所以博客管理的较少 年前事情太多啦 全在工作 天天加班 也是最近轻松一点 博客暂时不能加新东西了 提升自己先</p><h2 style=\"text-align: start;\">动画 ✅</h2><p style=\"text-align: start;\">最近用 IntersectionObserver 简单的写了一个元素出现在视图中的进场动画和退场动画，感觉还行，但是和成熟的动画库比起来差远了。图片加载动画也写了一个指令来显示。<br>2023 年 11 月 1 日 已经该用专业的动画库 gsap 来改进了动画，会丝滑一些。</p><h2 style=\"text-align: start;\">敏感词过滤 ✅</h2><p style=\"text-align: start;\">目前只过滤了几个敏感词，敏感词库太多了，好难整理呀，格式化都快疯了就放弃了。只能说防君子不防小人，请大家善良发言。<br>2023 年 11 月 1 日</p><h2 style=\"text-align: start;\">用户点赞 ✅</h2><p style=\"text-align: start;\">之前：<br>点赞信息目前是存到本地的，但是本地 localStorage 被清空了就没有了，所以后面想把文章、说说点赞加在数据库里，加一个字段保存用户的 id，来判断当前用户是否点赞。<br>现在：<br>点赞功能重做了，使用了表来存，还加了说说的点赞</p><h2 style=\"text-align: start;\">音乐播放器 ✅</h2><p style=\"text-align: start;\">音乐播放器是纯手撸的，功能还很少，后续加一些功能吧，组件代码写的有点不太优雅，可以写一套类似 hooks 来控制的，现在很多逻辑都是写在组件里，想实现随处可用就有点难。</p><h2 style=\"text-align: start;\">留言 ✅</h2><p style=\"text-align: start;\">之前：<br>留言数据库设计的字段太少，可扩展性不高，之前看了一个专门搞设计写的留言(yike)，后续想改成那样<br>现在：<br>已经写好了，哈哈</p><h2 style=\"text-align: start;\">用户登录 ✅</h2><p style=\"text-align: start;\">之前<br>用户登录刚开始写的时候是存在了 ctx.state 下,可以通过 state 直接获取当前的用户信息，但是当多个用户登录的时候就会被挤掉；还可以通过 token 解密来获取用户信息，就需要请求携带 token，token 是可以伪造的，打算后面再加一次密；没有引入安全框架，自己写一套安全逻辑还是太繁琐了，个人觉得 token 就够用了。前端是直接使用的用户 id 来获取用户信息的，之前被同学发现了这个秘密，直接在本地修改用户 id 就可以切换用户了，所以我加了一次密，嘿嘿<br>现在：<br>根据用户 token 来获取用户信息可以解决这个问题，已经解决了</p><h2 style=\"text-align: start;\">9 月 28 日 ✅</h2><p style=\"text-align: start;\">引入 prettier 格式化代码，使代码看起来优美一些<br>引入 eslint 校验代码，确实改了许多写的不好的地方，比如忘记写 key 的情况<br>优化了评论组件，实现了下标的控制，表情改为使用 unicode 编码的表情符号。<br>首页改成了使用了一言 api 的每日一言来获取名言警句。<br><a href=\"https://luckycola.com.cn/public/docs/shares/api/yiyan.html\" target=\"\">官网</a></p><h2 style=\"text-align: start;\">10 月 1 日 ✅</h2><p style=\"text-align: start;\">增加了首次加载的动画，根据开发规范规范了代码<br>可能是 vue3 的版本迭代了，之前的组件自动导入在新版本不支持，也有可能是我下了自动导入插件，我忘记了，就把一些公共组件重新导入了一下(尽量没有使用一些听起来不太规范的方式写代码，这样大家参考我的代码不会遇到太多问题)，可以直接使用我的组件在自己的项目里，只要是技术栈一致，版本没有差一个大版本就行。如果有问题的话，建议去看一看最新的文档的写法，我的博客都快开发一年了，一些框架肯定会有大大小小的更新的。</p><h2 style=\"text-align: start;\">重大 bug 修改记录</h2><h3 style=\"text-align: start;\">7 月</h3><p style=\"text-align: start;\">有童鞋发现了我的用户信息是通过本地的用户 id 去取的，于是便可以通过修改 id 去篡改用户，还好这位善良的童鞋发现了这个 bug，所以我后面对本地用户加了一次密，其实可以通过 token 拿到用户信息的，但是目前这个博客对这方面的需求不是很大，所以咱们就暂时先这样吧。使用 token 去取用户信息其实我有写，但是我去改的话可能还会搞个 token 无感刷新，还没想通这个无感刷新对博客项目的实际帮助，所以就暂时不写。</p><h3 style=\"text-align: start;\">9 月 6 日</h3><p style=\"text-align: start;\">有童鞋在部署博客的时候，使用宝塔面板安装的 pm2 可视化工具部署，明明博客的端口号是 8888，但是 pm2 给识别的却是 3000，我也是百思不得其解，在经过一个上午断断续续的摸鱼测试后发现，是我的教程写的有问题，运行目录不对，宝塔在选择运行文件的时候自动给我们选择了运行目录，其实那个目录是不对的，都怪博主没有认真写文档。（此时我的解决方法就是放弃 pm2 可视化工具，直接使用命令 npm run prd 去运行脚本启动服务，不用管那些乱七八糟的，就是简单粗暴，最能解决问题）<br>但是，这不符合我们洁癖程序员的准则<br>然后我就开始了漫长的测试<br>首先我修改了项目启动文件的位置，改到了最外层，这样 pm2 就可以自动拿到正确的运行目录。<br>但是，当我满怀期待的点击启动以后，还是运行报错，打开报错日志一看，哦.......，原来是数据库没连上，我认认真真检查了.env 下的数据库名称、账号、密码无误后，再次满怀期待地运行项目，还是连不上，wq。<br>最后实在是没办法了，出大招吧，一个点一个点地跟着代码走，终于发现了数据库密码在 pm2 可视化工具去启动的时候，没有了，你敢信，我那么大一串密码，说没有就没有。使用命令行去运行的时候就没事。<br>于是我猜测是数据库密码的命名有冲突，于是就改了一下数据库密码的名称，从 MYSQL_PWD 改为了 MYSQL_PASSWORD，再次运行，wq，连上了，pm2 的端口号也可以和我们配置的端口号对上了，芜湖，起飞。</p><h3 style=\"text-align: start;\">12 月 17 日</h3><p style=\"text-align: start;\">今天做了使用 minio 来进行图片的上传 之前使用的七牛云或者是上传到服务器的指定目录 效果都不是很好 因为服务器文件访问速度有限 就搁置了 后来了解到了 minio 于是就装了一个 minio 上传到 minio 里 minio 也是装在服务器里 只是访问速度很快 做了一下午 效果还不错 以后都不用压缩图片了 之前写压缩是因为七牛云免费的版本传不了太大的 现在自己的服务器 可以适当压缩率低一些<br>优化了后台所有页面的布局 按照填满整个屏幕的规则去填充的 会比之前的好看一些 舒服一些 也不会出现很多内容太多了滚动到很下面去了 直接一个屏幕就能看完</p><p style=\"text-align: start;\"><br></p>', '/litao/5edf2b6d-4656-406d-be8a-497a809814cb.jpg', 1, 1, 1, '', '2026-03-25 18:43:52', '2026-04-25 15:16:30', '描述博客的优化史，以及需要优化的事项', 1001, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (19, 'Vue3动态渲染组件$t动态切换时更新失效', 1, 11, '<h2 style=\"text-align: start;\">bug还原</h2><p style=\"text-align: start;\">我们在项目内编写高级组件时，会定义好一个schema，比如很多UI库的表格，可以通过传入columns来进行渲染表格列。<br>我封装的组件则是以以下的配置形式来动态渲染表单</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">{\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  },\n}</code></pre><p style=\"text-align: start;\">那么我们在使用这个schema时，通常是以对象的形式定义为响应式的对象，这样的话，我可以实时的修改配置，组件内也会随之更新，但是国际化切换却有问题，切换中英文的时候，组件的label并没有实时切换，那么这个问题出现的原因就是我们传入的列在传入到下一个组件后 $t 响应式失效了。</p><h2 style=\"text-align: start;\">如何解决</h2><p style=\"text-align: start;\">那么，如何解决呢？<br>其实很简单，很多表格的源码里，传入的schema都是使用箭头函数来传入的，也就是使用schema之前，会使用hooks来传入参数，然后再返回，这里我们既可以对列表进行类型限制(传入泛型)，也可以传入箭头函数，通过计算属性来获得有响应式的 schema ，如果说只是需要解决国际化响应式的问题，那么我们在传入列表schema，使用箭头函数来传入就好了，这样就能保持$t的响应式。</p><p style=\"text-align: start;\">代码如下，组件内也对箭头函数的返回值进行获取就可以了</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">() =&gt; ({\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  })\n}</code></pre><h2 style=\"text-align: start;\">进阶一些的问题</h2><p style=\"text-align: start;\">那么我们顺利的解决了响应式的问题，但是又出现了一个新的情况，就是我的组件内一些选项可能是动态渲染的，比如我要获取人员选择呀、菜单选择之类的，箭头函数的话是不能修改内部的值的，那么我们应该如解决呢？<br>这里我的解决方式是使用 hooks 代码如下</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">import type { Reactive } from \'vue\';\nimport { computed, reactive } from \'vue\';\nimport type { ConfigFormObjectType, Recordable } from \'@/components/advanced/config-form/config-form-type\';\n\ntype FieldsFn&lt;T extends Recordable = Recordable&gt; = () =&gt; ConfigFormObjectType&lt;T&gt;;\n\nfunction useConfigForm&lt;T extends Recordable = Recordable&gt;(fields: FieldsFn&lt;T&gt;) {\n  // 既要 响应式(reactive) 又要 国际化的响应式(箭头函数 + computed)\n  const formFields = computed&lt;Reactive&lt;ConfigFormObjectType&lt;T&gt;&gt;&gt;(() =&gt; reactive(fields()));\n  return formFields;\n}\n\nexport { useConfigForm };</code></pre><p style=\"text-align: start;\">hooks 使用方式</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">const formFields = useConfigForm&lt;Model&gt;(() =&gt; ({\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  },\n})</code></pre><p style=\"text-align: start;\">这样即对用户传入的箭头函数进行了计算属性，也保持了原来schema的响应式，完美的解决了schema的响应式问题和国际化$t的响应式问题。<br>这里返回的是响应式的 formFields，可以实时的对formFields内的数据进行修改，修改后也能响应式的更新到组件内部。</p><p style=\"text-align: start;\">你们还有更好的解决方式吗？欢迎评论</p><p><br></p>', '/litao/99fa8d64-8828-4ef4-8d94-90fb9fd7a379.jpg', 1, 1, 1, '', '2025-03-25 18:47:46', '2026-05-30 16:25:00', '封装的高级组件，组件内部$t渲染的label在切换国际化时响应式失效，不能实时更新', 5, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (20, '如何处理Promise.reject返回的数据', 1, 11, '<p style=\"text-align: start;\">通常我们的项目里都会封装axios 而比较重要的则是如何拦截axios的返回值 对返回值进行过滤后 再返回给我们的请求方法 这样的好处是可以对返回值进行一次预处理 或者是全局处理等</p><p style=\"text-align: start;\">而最近我在使用项目里二次封装的axios时 遇到了一个问题 代码如下</p><pre><code class=\"language-js\">// 添加响应拦截器\nhttp.interceptors.response.use(\n  function (response) {\n    return response.data;\n  },\n  function (error) {\n    return Promise.reject(error);\n  }\n);</code></pre><p style=\"text-align: start;\">上面是简化过的代码 就是在进行响应拦截时 我们遇到正常的请求 是直接返回 response.data 从而我们可以在 .then 回调里拿到返回的数据 但是当后端报错了 走 error 回调的时候 我们返回的是 一个Premise.rejcet(error) 我们无法通过.then获取到返回的数据<br>有这样一个场景 如果我们是点击保存的时候 给按钮增加了一个loading效果 那我们怎么知道后端报错了 然后关闭loading呢 我去 MDN官方文档上看了Promise的使用方法 <a href=\"https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Global_Objects/Promise/reject\" target=\"\">Promise.reject</a> 原来使用 .catch方法就可以捕获到reject返回的错误 一直没有处理过类似的问题 所以一直不知道这个使用方式 说起来挺尴尬的 公司里大部分人都不知道可以这样</p><p style=\"text-align: start;\">其实后端报错不应该返回 status = 500 因为那种保存报错不是 服务器/后端代码 的错误 而是后端在校验数据时抛出的错误 后端图方便 直接抛的是全局异常 并没有定义规范的 code 和错误信息去抛出 而是直接暴力抛出全局异常 这样的异常http状态是 500 对前端非常不友好 因为 我们需要去 .catch 才能捕获到异常<br>而如果接口返回 http状态是 200 且定义了 错误 code 和错误信息 我们只需要在 .then 方法里去判断code即可</p><p style=\"text-align: start;\">实际上 http 状态是 500 这种错误应该是服务端代码写的有问题 正常的错误提示不应该用 500 的状态 应该使用错误code 和提示信息 不过能学习到 promise.catch方法还是挺开心的</p><p><br></p>', '/litao/673453ca-e24b-4692-b6cc-eaa0b83a5164.jpg', 2, 1, 1, '', '2026-03-25 18:53:15', '2026-05-30 10:50:00', '本文讲述了我在工作中使用Promise时遇到的问题', 1, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (21, 'vue2/3如何快速重置表单数据', 1, 11, '# vue2 中的解决方案\n\n```js\nexport default {\n  data() {\n    return {\n      formData: {\n        name: \"\",\n      },\n    };\n  },\n  methods: {\n    clearFormData() {\n      //    1、Object.assign 合并初始对象的属性\n      Object.assign(this.formData, this.$options.data().formData);\n      //    2、或者 直接等于也可以\n      this.formData = this.$options.data().formData;\n    },\n  },\n};\n```\n\n原理：\n因为 data 是一个函数 vue 将 data 函数赋值在$options上 所以在调用 this.$options.data() 获取到的数据是函数的返回值 由于函数存在闭包的特性 所以返回的数据是新的一份值 也就是初始值\n\n# vue3 中的解决方案\n\n1、函数方案 利用闭包的特性\n\n```js\nconst originData = () => ({\n  name: \"\",\n});\nconst formData = reactive(originData());\n\nconst clearFormData = () => {\n  Object.assign(formData, originData());\n};\n```\n', '/litao/a66afe37-dcaf-4286-8653-8d694e4b4f80.png', 2, 1, 1, '', '2026-04-01 15:26:41', '2026-06-15 13:10:00', '111111111', 1, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (22, 'js基础复习', 1, 11, '# 1.js的数据类型分为:基本数据类型和引用数据类型\n  基本数据类型有:字符串(String),数值(Number),布尔(Boolean),定(Null),未定义（Undefined）、Symbol。\n  引用数据类型有:对象Object,数组Array,函数Function还有两个特殊的对象分别是正则RegExp和日期Date\n\n#  2. Null和undefined的区别\n  undefined是js的历史遗留bug，他们两个的区别一个是未定义，一个是定义了但是值未空\n\n\n#  3. 作用域：就是在规定范围类有效，离开后就无效，作用域分为全局作用域和局部作用域\n  作用域链：这是一种查找规则比如我们有一个函数这个函数里面有一个叫a的变量字面量是10然后这个函数内部也有一个函数也有一个相同的变量当我们使用这个相同的变量时按照就近原则开始查找没找到就往上找就形成了作用域链\n\n# 4.var,let,const区别\nvar:存在变量提升，也就是说跨域先使用后生命，var不存在块级作用域并且var跨域重复多次生命。而let和const就不存在\nvar和let修改变量值而const不能因为const是常量，常量不能修改\n\n5.事件流事件完整执行过程中的流动路径\n事件流分两个主要阶段，一个是捕获阶段，一个是冒泡阶段，捕获阶段就是从(这里的大也就是dom的根元素)大到小进行执行也就是从上到下，而冒泡阶段就是从小到大也就是从下到上执行，我们通过对addEventListenr设置它的第三个参数来确定是捕获还是冒泡\n\n6.事件委托，从字就能看出他是什么意思，我举一个例子，就是我有一个父盒子然后下面有很多字盒子，以往我们都需要对每个子盒子进行遍历然后绑定事件有了事件委托我们只需要对父盒子绑定事件然后通过事件对象里面的target进行委托，这样就能是哪个子盒子委托的\n\n7.能讲一下浅克隆和深度克隆吗\n从字面意思就能理解他们的作用是什么，浅克隆就是克隆外层的简单值对于内层引用类型的拷贝的是地址值，浅克隆跨域通过手写，或者Object下内置了一个方法还跨域通过展开运算符进行浅克隆，然后深克隆就是跨域克隆最内层的复杂数据类型跨域通过手写递归函数实现或者第三方库\n\n\n8.能讲一下事件循坏吗？\n由于js是单线程的，然后js就引入了基于事件循坏的并发模型来模拟并发编程，事件循坏主要负责处理同步代码和异步代码的执行流程，从而不会因为阻塞而导致程序出现卡顿现象，事件循坏的任务分为宏任务和微任务，宏任务就是处理浏览器的异步代码而微任务就是处理js引擎的异步代码，浏览器的异步代码有script脚本已经定时器用户交互事件等，而js引擎的异步代码有Promise.then(),执行流程是先执行同步代码空间时间内依次处理微任务队列中的代码直到微任务代码全部执行完出栈后执行宏任务\n\n9.垃圾回收机制\njs内存的分配和回收是自动完成后，内存在不使用的适合会有垃圾回收机制进行回收。js中内存分配的生命周期有内存分配也就是我们声明变量的适合，内存使用，也就是读写操作也就是使用变量函数等，然后垃圾回收机制由垃圾回收器进行回收，全局变量一遍不会回收只有当页面关闭才会回收，一般局部变量不用了就会被自动回收，如果内存未被正确释放或者回收就会导致内存泄漏：内存泄漏就是系统为程序分配相应内存时由于某个原因导致该内存未能正确释放，垃圾回收机制的常用算法有引用计数法和标记清楚，ie就是采用了引用计数法，引用计数法的原理就是每使用一次就累加一次不用了就减直到减为0就释放该部分内存，引用计数法存子一个漏洞会出现循坏引用，就是两个对象相互引用导致他们永远不可能被减到0被释放而标记清楚法就是从根部开始扫描js中也就是全局对象开始扫描，一层一层往下扫找到了就不回收没有找到就进行回收。\n\n10.闭包\n闭包就是内存函数+外层函数的变量，就是我有一个函数a然后函数a中有一个函数b函数b使用了函数a的变量两者进行了捆绑就形成了闭包，主要用于数据的封装防止外部擅自修改，我的主页使用场景主要时比如购物车价格计算\n\n11.箭头函数和普通函数区别\n他们的主要区别在this问题，箭头函数不会创建this，他的内部this执行的是他的上一级而普通函数会创建this执行的是他的调用者\n\n11.new的过程\n首先是在内存中创建一个新的对象这个对象叫实例化对象，然后this指向这个新的对象，执行构造函数代码通过this为实例对象添加新的属性\n最后返回一个新的对象\n\n12.原型和原型链\n每个对象中都存在原型，原型就是一个对象也叫原型对象，比如构造函数里面自带一个prototype的原型对象，而原型链是一种查找规则首先从实例对象__proto__这个__proto__叫对象原型它指向当前构造函数的prototype而prototype也会有一个__proto__指向父级的prototype直到指向为null这种查找规则形成了一种链也就是原型链\n\n13.call,apply,bind区别\n他们三个但是改变this指向，call,apply会立即调用而bind不会需要把它赋值给一个变量然后调用那个变量才会指向还有apply的第二参数的传参形式不一样apply数组参数。\n14.什么是防抖什么是节流他们的区别\n节流就是单位时间内，频繁触发，只执行一次\n防抖技术单位时间内频繁触发，只执行最后一次，\n他们两个的区别是节流适合高频触发下而防抖适合频率不是特别高，他们的核心原理都是采用了闭包和定时器的延迟，防抖场景有比如我们为一个输入框设计输入请求，我们不希望它每输入一个就请求一次而是在单位时间内只执行最后一次，而节流的场景有比如我们为一个视频设计一个历史缓存功能，需要缓存视频的播放时间，我们不需要它高频率缓存而是间隔1秒缓存一次。\n15能将一些promise吗\npromise是一个对象，用来表示异步操作的状态，默认有三种状态一种是默认值一种是兑现成功一种是兑现失败兑现成功是promise的.then方法兑现失败使用promise的.catch\n16.回调地狱\n回调地狱就是在一个回调函数里面声明一个回调函数然后一直声明下去可能就会出发回调地狱问题，缺点就是代码可读性差异常无法捕获，然后可以通过.then或者async/await', '/litao/bdcb5726-0418-49af-b2af-b34df87c7f4f.png', 1, 1, 1, '', '2025-04-12 18:22:01', '2026-06-18 11:35:00', 'js面试基础理解', 4, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (23, 'addds', 1, 11, '#### 132145325235', '/litao/7c9c048f-d972-4d17-a6ba-be738db502ac.png', 1, 1, 1, '', '2026-04-14 22:48:19', '2026-05-30 15:50:00', 'dafa', 6, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (24, 'test', 1, 11, '# test', '/litao/93d8f7c5-18bc-4bdb-8202-7848d4db4eba.png', 1, 1, 1, '', '2026-04-14 22:50:03', '2026-05-30 16:25:00', 'test', 6, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (25, 'test2', 1, 11, 'test2', '/litao/e3c4bb3f-ef0b-4765-9853-4b6a6cf473d8.png', 1, 1, 1, '', '2026-04-14 22:53:04', '2026-06-15 20:10:00', '31521', 5, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (26, '14', 1, 10, '1531', '/litao/5f30a2a6-dcf3-4c53-b221-54f089d3433d.png', 2, 1, 1, '', '2026-04-14 23:20:28', NULL, '135', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (27, '436', 1, 11, '3与4', '/litao/4a595b8f-2636-4f82-8ab0-848877c024ce.png', 2, 1, 1, '', '2026-04-14 23:20:41', NULL, '其5', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (28, '325346', 1, 11, '346347', '/litao/16ec8a27-e54b-414e-844e-cb7416269fbb.png', 2, 1, 1, '', '2026-04-14 23:21:04', NULL, '326', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (29, 'test3', 1, 12, 'test3', '/litao/d4a6f8f6-ca17-486a-bb87-8e6d403d4ff6.png', 1, 1, 1, '', '2026-04-15 19:29:24', '2026-06-18 11:55:00', 'test3', 14, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (30, '36346', 1, 11, '43734737', '/litao/330d5e64-b023-4917-aa8b-e816f0f5d368.jpg', 2, 1, 1, '', '2026-04-26 16:01:33', NULL, '43636', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (31, '777777777777', 1, 11, '58568', '/litao/e7dde566-adbd-4280-ad00-fae8a28f238f.png', 2, 1, 1, '', '2026-04-26 16:13:32', '2026-06-15 13:00:00', '76666', 1, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (32, '8708089', 1, 10, '-89-89=89=98=', '/litao/63f122f9-a222-4b81-a1cf-0c958075adf7.png', 2, 1, 1, '', '2026-04-26 16:17:54', NULL, 'gkghk', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (33, 'test1352352352', 1, 11, '326243f2f2f234', '/litao/6d14bd4e-39f3-4e75-baff-a6e8e974bb03.png', 2, 1, 1, '', '2026-04-26 16:24:31', NULL, 'f34y3', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (34, 'sgdsg', 1, 11, 'eshsehsrh', '/litao/8bc699a1-baea-4f3f-bd9e-2d2294ac6a89.png', 2, 1, 1, '', '2026-04-26 16:31:19', NULL, 'eshrj', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (35, 'sagag', 1, 12, 'sehgsehseh', '/litao/4fac8823-d08c-40be-966c-5e3179a549ea.png', 2, 1, 1, '', '2026-04-26 16:41:15', NULL, 'drjtk', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (36, '325235', 1, 11, '236236', '/litao/389143fe-32a4-4be2-aa04-53215832cc2c.png', 2, 1, 1, '', '2026-04-26 16:46:49', '2026-05-30 15:35:00', '2362', 1, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (37, 'gese', 1, 11, 'eshsehs', '/litao/0bf1cce3-2eed-4002-9277-fab3d337ec7d.png', 2, 1, 1, '', '2026-04-28 20:03:27', '2026-05-30 15:35:00', 'eshs', 2, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (38, '54745', 1, 12, '458548', '/litao/5283c414-44d1-48c9-ba9a-f9c4d982838a.png', 2, 1, 1, '', '2026-04-28 20:03:59', '2026-05-30 15:35:00', '54845', 6, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (39, 'dgs', 1, 11, 'sehsh', '/litao/5931a90b-99b2-472a-84f1-9cbd112e1c30.jpg', 2, 1, 1, '', '2026-04-28 20:41:42', NULL, 'rdjh', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (40, '325', 1, 10, '26236', '/litao/56ff9e3d-9760-4fbd-8bc2-3925ac03ff01.jpg', 1, 1, 1, '', '2026-04-28 20:46:09', '2026-05-30 16:05:00', '262', 7, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (41, '1111111111111', 1, 10, '1111111111', '/litao/e131b199-e612-4155-880b-59005dd66039.png', 2, 1, 1, '', '2026-04-28 20:47:06', NULL, '1111111', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (42, '2134', 1, 10, '### 235555555', '/litao/bc4b1fc1-2ec8-49e4-8ebb-58b610353d00.jpg', 2, 1, 1, '', '2026-04-28 21:36:33', '2026-05-22 16:35:00', '24325', 1, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (43, '23555555555', 1, 11, '54366666', '/litao/6f261e2a-8cac-49cb-b147-466464942052.jpg', 2, 1, 1, '', '2026-04-28 21:38:20', NULL, 'ery', NULL, NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (44, '99999999999', 1, 10, '888888888888888', '/litao/b17fc50a-68c3-4978-84ed-470ff9d0d2c5.jpg', 1, 1, 1, '', '2026-04-28 21:43:29', '2026-06-15 14:05:00', '8888888', 10, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (45, 'test6', 1, 10, 'test5', '/litao/e43c9960-3c54-47c4-9bf2-f0680e524412.jpg', 1, 1, 1, '', '2026-04-28 21:50:12', '2026-06-15 13:45:00', '326246', 11, 1, NULL, NULL);
INSERT INTO `blog_article` VALUES (46, 'testtest', 1, 11, 'testtest', '/litao/a50ec96e-f216-4cc3-a91f-f420985821ed.png', 2, 1, 1, '', '2026-06-15 12:48:27', '2026-06-15 12:50:00', 'testtest', 1, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for blog_article_tag
-- ----------------------------
DROP TABLE IF EXISTS `blog_article_tag`;
CREATE TABLE `blog_article_tag`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `article_id` int NULL DEFAULT NULL COMMENT '文章id',
  `tag_id` int NULL DEFAULT NULL COMMENT '标签id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 80 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_article_tag
-- ----------------------------
INSERT INTO `blog_article_tag` VALUES (31, 19, 5, '2026-03-25 18:47:46', NULL);
INSERT INTO `blog_article_tag` VALUES (32, 19, 6, '2026-03-25 18:47:46', NULL);
INSERT INTO `blog_article_tag` VALUES (33, 20, 6, '2026-03-25 18:53:15', NULL);
INSERT INTO `blog_article_tag` VALUES (34, 20, 5, '2026-03-25 18:53:15', NULL);
INSERT INTO `blog_article_tag` VALUES (35, 21, 4, '2026-04-01 15:26:41', NULL);
INSERT INTO `blog_article_tag` VALUES (36, 21, 6, '2026-04-01 15:26:41', NULL);
INSERT INTO `blog_article_tag` VALUES (37, 21, 7, '2026-04-01 15:26:41', NULL);
INSERT INTO `blog_article_tag` VALUES (38, 22, 5, '2026-04-12 18:22:01', NULL);
INSERT INTO `blog_article_tag` VALUES (39, 23, 5, '2026-04-14 22:48:19', NULL);
INSERT INTO `blog_article_tag` VALUES (40, 23, 6, '2026-04-14 22:48:19', NULL);
INSERT INTO `blog_article_tag` VALUES (41, 24, 5, '2026-04-14 22:50:03', NULL);
INSERT INTO `blog_article_tag` VALUES (42, 24, 6, '2026-04-14 22:50:03', NULL);
INSERT INTO `blog_article_tag` VALUES (43, 24, 4, '2026-04-14 22:50:03', NULL);
INSERT INTO `blog_article_tag` VALUES (44, 25, 4, '2026-04-14 22:53:04', NULL);
INSERT INTO `blog_article_tag` VALUES (45, 25, 6, '2026-04-14 22:53:04', NULL);
INSERT INTO `blog_article_tag` VALUES (46, 26, 4, '2026-04-14 23:20:28', NULL);
INSERT INTO `blog_article_tag` VALUES (47, 26, 5, '2026-04-14 23:20:28', NULL);
INSERT INTO `blog_article_tag` VALUES (48, 27, 4, '2026-04-14 23:20:41', NULL);
INSERT INTO `blog_article_tag` VALUES (49, 28, 4, '2026-04-14 23:21:04', NULL);
INSERT INTO `blog_article_tag` VALUES (50, 29, 9, '2026-04-15 19:29:24', NULL);
INSERT INTO `blog_article_tag` VALUES (51, 29, 7, '2026-04-15 19:29:24', NULL);
INSERT INTO `blog_article_tag` VALUES (52, 18, 5, '2026-04-20 14:46:41', NULL);
INSERT INTO `blog_article_tag` VALUES (53, 18, 6, '2026-04-20 14:46:41', NULL);
INSERT INTO `blog_article_tag` VALUES (54, 30, 4, '2026-04-26 16:01:33', NULL);
INSERT INTO `blog_article_tag` VALUES (55, 30, 6, '2026-04-26 16:01:33', NULL);
INSERT INTO `blog_article_tag` VALUES (56, 31, 5, '2026-04-26 16:13:32', NULL);
INSERT INTO `blog_article_tag` VALUES (57, 31, 6, '2026-04-26 16:13:32', NULL);
INSERT INTO `blog_article_tag` VALUES (58, 32, 5, '2026-04-26 16:17:54', NULL);
INSERT INTO `blog_article_tag` VALUES (59, 33, 6, '2026-04-26 16:24:31', NULL);
INSERT INTO `blog_article_tag` VALUES (60, 34, 6, '2026-04-26 16:31:19', NULL);
INSERT INTO `blog_article_tag` VALUES (61, 34, 8, '2026-04-26 16:31:19', NULL);
INSERT INTO `blog_article_tag` VALUES (62, 35, 5, '2026-04-26 16:41:15', NULL);
INSERT INTO `blog_article_tag` VALUES (63, 36, 4, '2026-04-26 16:46:49', NULL);
INSERT INTO `blog_article_tag` VALUES (64, 36, 6, '2026-04-26 16:46:49', NULL);
INSERT INTO `blog_article_tag` VALUES (65, 37, 5, '2026-04-28 20:03:27', NULL);
INSERT INTO `blog_article_tag` VALUES (66, 37, 6, '2026-04-28 20:03:27', NULL);
INSERT INTO `blog_article_tag` VALUES (67, 38, 6, '2026-04-28 20:03:59', NULL);
INSERT INTO `blog_article_tag` VALUES (68, 39, 5, '2026-04-28 20:41:42', NULL);
INSERT INTO `blog_article_tag` VALUES (69, 40, 4, '2026-04-28 20:46:09', NULL);
INSERT INTO `blog_article_tag` VALUES (70, 41, 4, '2026-04-28 20:47:06', NULL);
INSERT INTO `blog_article_tag` VALUES (71, 42, 5, '2026-04-28 21:36:33', NULL);
INSERT INTO `blog_article_tag` VALUES (72, 43, 5, '2026-04-28 21:38:20', NULL);
INSERT INTO `blog_article_tag` VALUES (73, 44, 5, '2026-04-28 21:43:29', NULL);
INSERT INTO `blog_article_tag` VALUES (77, 45, 4, '2026-06-15 10:45:31', NULL);
INSERT INTO `blog_article_tag` VALUES (78, 46, 5, '2026-06-15 12:48:27', NULL);
INSERT INTO `blog_article_tag` VALUES (79, 46, 6, '2026-06-15 12:48:27', NULL);

-- ----------------------------
-- Table structure for blog_category
-- ----------------------------
DROP TABLE IF EXISTS `blog_category`;
CREATE TABLE `blog_category`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` varchar(55) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_category
-- ----------------------------
INSERT INTO `blog_category` VALUES (10, '后端', '2025-11-25 21:08:39', NULL);
INSERT INTO `blog_category` VALUES (11, '前端', '2025-11-26 12:42:08', NULL);
INSERT INTO `blog_category` VALUES (12, 'docker', '2026-04-15 19:28:51', NULL);

-- ----------------------------
-- Table structure for blog_chat_message
-- ----------------------------
DROP TABLE IF EXISTS `blog_chat_message`;
CREATE TABLE `blog_chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '1-公聊 2-私聊',
  `content_type` tinyint NOT NULL DEFAULT 1 COMMENT '1-文本 2-图片',
  `sender_id` bigint NOT NULL,
  `sender_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `sender_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '',
  `receiver_id` bigint NULL DEFAULT NULL,
  `receiver_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '接收者昵称',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type_sender`(`type` ASC, `sender_id` ASC) USING BTREE,
  INDEX `idx_type_receiver`(`type` ASC, `receiver_id` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_chat_message
-- ----------------------------
INSERT INTO `blog_chat_message` VALUES (1, 1, 1, 9, 'litao6', '', NULL, NULL, '11', 1, '2026-06-16 13:12:43');
INSERT INTO `blog_chat_message` VALUES (2, 1, 1, 10, 'gaojie', '', NULL, NULL, '111', 1, '2026-06-16 13:13:31');
INSERT INTO `blog_chat_message` VALUES (3, 2, 1, 10, 'gaojie', '', 9, NULL, '1111111', 1, '2026-06-16 13:13:43');
INSERT INTO `blog_chat_message` VALUES (4, 1, 1, 10, 'gaojie', '', NULL, NULL, '[face:laugh]', 1, '2026-06-16 13:14:11');
INSERT INTO `blog_chat_message` VALUES (5, 1, 2, 10, 'gaojie', '', NULL, NULL, '/litao/db80ed10-9339-4bed-a9d9-83940526596b.jpg', 1, '2026-06-16 13:16:20');
INSERT INTO `blog_chat_message` VALUES (6, 1, 1, 9, 'litao6', '', NULL, NULL, '[face:smile][face:smile]', 1, '2026-06-16 13:16:28');
INSERT INTO `blog_chat_message` VALUES (7, 2, 1, 10, 'gaojie', '', 10, NULL, '11111111', 1, '2026-06-16 13:17:32');
INSERT INTO `blog_chat_message` VALUES (8, 2, 1, 10, 'gaojie', '', 10, NULL, '11', 1, '2026-06-16 13:17:36');
INSERT INTO `blog_chat_message` VALUES (9, 1, 1, 9, 'litao6', '', NULL, NULL, '1', 1, '2026-06-16 13:17:41');
INSERT INTO `blog_chat_message` VALUES (10, 2, 1, 9, 'litao6', '', 10, NULL, '111', 1, '2026-06-16 13:28:44');
INSERT INTO `blog_chat_message` VALUES (11, 2, 1, 9, 'litao6', '', 10, NULL, '111', 1, '2026-06-16 13:33:16');
INSERT INTO `blog_chat_message` VALUES (12, 2, 1, 9, 'litao6', '', 10, NULL, '11111', 1, '2026-06-16 13:37:29');
INSERT INTO `blog_chat_message` VALUES (13, 2, 1, 9, 'litao6', '', 9, NULL, '111', 1, '2026-06-16 13:42:29');
INSERT INTO `blog_chat_message` VALUES (14, 2, 1, 9, 'litao6', '', 10, NULL, '111', 1, '2026-06-16 13:42:33');
INSERT INTO `blog_chat_message` VALUES (15, 2, 1, 9, 'litao6', '', 10, NULL, '3131534', 1, '2026-06-16 13:43:39');
INSERT INTO `blog_chat_message` VALUES (16, 2, 1, 9, 'litao6', '', 10, NULL, '325262462462', 1, '2026-06-16 13:44:04');
INSERT INTO `blog_chat_message` VALUES (17, 1, 1, 10, 'gaojie', '', NULL, NULL, '31414', 1, '2026-06-16 13:46:22');
INSERT INTO `blog_chat_message` VALUES (18, 1, 1, 9, 'litao6', '', NULL, NULL, '13141', 1, '2026-06-16 13:46:41');
INSERT INTO `blog_chat_message` VALUES (19, 1, 1, 9, 'litao6', '', NULL, NULL, '41521', 1, '2026-06-16 13:46:42');
INSERT INTO `blog_chat_message` VALUES (20, 1, 1, 10, 'gaojie', '', NULL, NULL, '24525', 1, '2026-06-16 13:46:51');
INSERT INTO `blog_chat_message` VALUES (21, 1, 1, 10, 'gaojie', '', NULL, NULL, '54647647', 1, '2026-06-16 13:46:57');
INSERT INTO `blog_chat_message` VALUES (22, 1, 1, 10, 'gaojie', '', NULL, NULL, '3636', 1, '2026-06-16 13:47:05');
INSERT INTO `blog_chat_message` VALUES (23, 1, 1, 9, 'litao6', '', NULL, NULL, '1314', 1, '2026-06-16 13:48:07');
INSERT INTO `blog_chat_message` VALUES (24, 2, 1, 10, 'gaojie', '', 9, NULL, '3536', 1, '2026-06-16 13:48:14');
INSERT INTO `blog_chat_message` VALUES (25, 2, 1, 9, 'litao6', '', 9, NULL, '1', 1, '2026-06-16 13:52:52');
INSERT INTO `blog_chat_message` VALUES (26, 2, 1, 9, 'litao6', '', 10, NULL, '1111', 1, '2026-06-16 13:55:33');
INSERT INTO `blog_chat_message` VALUES (27, 2, 2, 9, 'litao6', '', 10, NULL, '/litao/67b9a135-839f-43e1-8e09-70a575ba2469.jpg', 1, '2026-06-16 13:57:39');
INSERT INTO `blog_chat_message` VALUES (28, 2, 2, 9, 'litao6', '', 10, NULL, '/litao/d9eb5bb6-4c98-4126-a90d-6c6978aa9c29.jpg', 1, '2026-06-16 13:59:20');
INSERT INTO `blog_chat_message` VALUES (29, 2, 2, 9, 'litao6', '', 10, NULL, '/litao/a61b651d-6a30-4c36-8f3d-db83c9606435.png', 1, '2026-06-16 13:59:41');

-- ----------------------------
-- Table structure for blog_comment
-- ----------------------------
DROP TABLE IF EXISTS `blog_comment`;
CREATE TABLE `blog_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID',
  `type` int NOT NULL DEFAULT 1 COMMENT '评论类型：1-文章评论，2-说说评论',
  `for_id` bigint NOT NULL COMMENT '文章ID',
  `from_id` bigint NOT NULL COMMENT '评论用户ID',
  `from_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论用户名',
  `from_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评论用户头像',
  `to_id` bigint NULL DEFAULT NULL COMMENT '回复目标用户ID',
  `to_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '回复目标用户名',
  `to_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '回复目标用户头像',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论内容',
  `thumbs_up` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评论者IP地址',
  `ip_address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP所在地',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_for_id`(`for_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_from_id`(`from_id` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 54 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_comment
-- ----------------------------
INSERT INTO `blog_comment` VALUES (21, NULL, 1, 40, 0, '游客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '132131', 0, '127.0.0.1', NULL, '2026-05-30 15:57:19', '2026-05-30 15:57:19');
INSERT INTO `blog_comment` VALUES (22, NULL, 1, 25, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '123✨', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:01:37', '2026-05-30 16:01:37');
INSERT INTO `blog_comment` VALUES (23, NULL, 1, 22, 0, '游客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, 'w21313', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:03:05', '2026-05-30 16:03:05');
INSERT INTO `blog_comment` VALUES (24, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, 'test', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:08:59', '2026-05-30 16:08:59');
INSERT INTO `blog_comment` VALUES (25, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, 'test2', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:09:23', '2026-05-30 16:09:23');
INSERT INTO `blog_comment` VALUES (26, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '21313', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:12:33', '2026-05-30 16:12:33');
INSERT INTO `blog_comment` VALUES (27, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '1313', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:12:47', '2026-05-30 16:12:47');
INSERT INTO `blog_comment` VALUES (28, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '23525', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:16:24', '2026-05-30 16:16:24');
INSERT INTO `blog_comment` VALUES (29, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '43', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:16:54', '2026-05-30 16:16:54');
INSERT INTO `blog_comment` VALUES (30, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '23424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:17:19', '2026-05-30 16:17:19');
INSERT INTO `blog_comment` VALUES (31, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '13131', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:19:23', '2026-05-30 16:19:23');
INSERT INTO `blog_comment` VALUES (32, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '324', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:19:32', '2026-05-30 16:19:32');
INSERT INTO `blog_comment` VALUES (33, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:19:38', '2026-05-30 16:19:38');
INSERT INTO `blog_comment` VALUES (34, NULL, 1, 24, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:20:19', '2026-05-30 16:20:19');
INSERT INTO `blog_comment` VALUES (35, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '2324', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:21:21', '2026-05-30 16:21:21');
INSERT INTO `blog_comment` VALUES (36, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '3242', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:21:26', '2026-05-30 16:21:26');
INSERT INTO `blog_comment` VALUES (37, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '4664', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:21:43', '2026-05-30 16:21:43');
INSERT INTO `blog_comment` VALUES (38, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '24', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:23:37', '2026-05-30 16:23:37');
INSERT INTO `blog_comment` VALUES (39, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '34535', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:23:47', '2026-05-30 16:23:47');
INSERT INTO `blog_comment` VALUES (40, NULL, 1, 19, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '4334', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:23:59', '2026-05-30 16:23:59');
INSERT INTO `blog_comment` VALUES (41, NULL, 1, 44, 0, 'litao', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '13434', 0, '0:0:0:0:0:0:0:1', NULL, '2026-05-30 16:30:42', '2026-05-30 16:30:42');
INSERT INTO `blog_comment` VALUES (46, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '1111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:08:33', '2026-06-15 21:08:33');
INSERT INTO `blog_comment` VALUES (47, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '1111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:08:34', '2026-06-15 21:08:34');
INSERT INTO `blog_comment` VALUES (48, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '111132424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:08:42', '2026-06-15 21:08:42');
INSERT INTO `blog_comment` VALUES (49, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '111132424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:08:42', '2026-06-15 21:08:42');
INSERT INTO `blog_comment` VALUES (50, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '111132424', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:08:42', '2026-06-15 21:08:42');
INSERT INTO `blog_comment` VALUES (51, NULL, 2, 10, 9, 'litao6', '', NULL, NULL, NULL, '1', 0, '0:0:0:0:0:0:0:1', NULL, '2026-06-15 21:09:52', '2026-06-15 21:09:52');

-- ----------------------------
-- Table structure for blog_config
-- ----------------------------
DROP TABLE IF EXISTS `blog_config`;
CREATE TABLE `blog_config`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `blog_name` varchar(55) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '博客名称',
  `personal_tagline` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '个性标签',
  `gitee_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '码云地址',
  `bilibili_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '哔哩哔哩地址',
  `github_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'Github地址',
  `qq` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'qq',
  `wechat` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信',
  `group_chat` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群',
  `blog_account` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '博客公告',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `blog_avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '博客头像',
  `avatar_bg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '博客背景',
  `view_count` bigint NULL DEFAULT NULL COMMENT '访问次数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_config
-- ----------------------------
INSERT INTO `blog_config` VALUES (1, '李韬', '。。。。。', 'https://gitee.com/mylitaoaa', 'https://account.bilibili.com/account/home?spm_id_from=333.1007.0.0', 'https://github.com/', '/litao/bee3484e-0da2-4398-a53e-add9c06be4da.jpg', '/litao/74002972-258b-4a78-b85c-4b9044383256.jpg', '无', '随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写', '2025-10-10 16:53:43', '2026-03-26 16:53:47', '/litao/9d5479eb-aaf6-46f8-adb0-38aab2d729d4.jpg', '/litao/b089bef5-68a7-4dcb-9a96-f02daf112448.jpg', 0);

-- ----------------------------
-- Table structure for blog_like
-- ----------------------------
DROP TABLE IF EXISTS `blog_like`;
CREATE TABLE `blog_like`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type` int NULL DEFAULT NULL COMMENT '点赞类型 1 文章 2 说说 3 留言 4 评论',
  `for_id` int NULL DEFAULT NULL COMMENT '点赞的id 文章id 说说id 留言id',
  `user_id` int NULL DEFAULT NULL COMMENT '点赞用户id',
  `createdAt` datetime NULL DEFAULT NULL,
  `updatedAt` datetime NULL DEFAULT NULL,
  `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'ip',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_like
-- ----------------------------
INSERT INTO `blog_like` VALUES (5, 1, 17, 1, '2026-04-06 17:00:48', '2026-04-06 17:00:48', '127.0.0.1');
INSERT INTO `blog_like` VALUES (7, 1, 22, 1, '2026-04-12 18:48:29', '2026-04-12 18:48:29', '127.0.0.1');
INSERT INTO `blog_like` VALUES (9, 1, 18, 1, '2026-04-25 15:39:27', '2026-04-25 15:39:27', '127.0.0.1');
INSERT INTO `blog_like` VALUES (10, 1, 19, 1, '2026-04-25 15:42:26', '2026-04-25 15:42:26', '127.0.0.1');
INSERT INTO `blog_like` VALUES (11, 1, 24, 1, '2026-05-22 15:44:31', '2026-05-22 15:44:31', '127.0.0.1');
INSERT INTO `blog_like` VALUES (12, 1, 29, 1, '2026-05-22 16:28:01', '2026-05-22 16:28:01', '127.0.0.1');
INSERT INTO `blog_like` VALUES (13, 1, 45, 1, '2026-05-22 16:31:26', '2026-05-22 16:31:26', '127.0.0.1');
INSERT INTO `blog_like` VALUES (14, 1, 44, 0, '2026-06-15 13:42:21', '2026-06-15 13:42:21', '127.0.0.1');
INSERT INTO `blog_like` VALUES (16, 2, 10, 9, '2026-06-15 21:01:46', '2026-06-15 21:01:46', '127.0.0.1');
INSERT INTO `blog_like` VALUES (17, 2, 9, 9, '2026-06-15 21:01:49', '2026-06-15 21:01:49', '127.0.0.1');
INSERT INTO `blog_like` VALUES (18, 2, 7, 9, '2026-06-15 21:02:01', '2026-06-15 21:02:01', '127.0.0.1');

-- ----------------------------
-- Table structure for blog_link
-- ----------------------------
DROP TABLE IF EXISTS `blog_link`;
CREATE TABLE `blog_link`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `site_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '网站名称',
  `site_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '网站描述',
  `site_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '网站头像',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '网站URL',
  `status` int NOT NULL DEFAULT 2 COMMENT '状态：1-通过 2-待审核 3-拒绝',
  `user_id` bigint NULL DEFAULT NULL COMMENT '提交用户ID',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '友链表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_link
-- ----------------------------
INSERT INTO `blog_link` VALUES (1, '111', '1111', '/litao/8a00b1d8-fe8a-414c-a607-7609f2b3a9f9.jpg', 'http://mrzym.top/#/home', 1, NULL, 0, NULL, NULL);

-- ----------------------------
-- Table structure for blog_message
-- ----------------------------
DROP TABLE IF EXISTS `blog_message`;
CREATE TABLE `blog_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID（游客为null）',
  `nick_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '游客' COMMENT '昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '头像URL',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '留言内容',
  `tag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `bg_color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'transparent' COMMENT '背景色',
  `bg_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '背景图片URL',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#676767' COMMENT '文字颜色',
  `font_size` int NULL DEFAULT 16 COMMENT '字体大小',
  `font_weight` int NULL DEFAULT 500 COMMENT '字体粗细',
  `like_times` int NULL DEFAULT 0 COMMENT '点赞数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `ip_address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP所在地',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-正常 2-隐藏 3-删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '留言板' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_message
-- ----------------------------
INSERT INTO `blog_message` VALUES (1, NULL, '游客42066', '', '111', NULL, '#fff5f5', '', '#e03e3e', 16, 500, 0, '127.0.0.1', NULL, 1, '2026-06-15 22:39:02', '2026-06-15 22:39:02');

-- ----------------------------
-- Table structure for blog_photo
-- ----------------------------
DROP TABLE IF EXISTS `blog_photo`;
CREATE TABLE `blog_photo`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `album_id` int NULL DEFAULT NULL COMMENT '相册id',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '照片地址',
  `status` int NULL DEFAULT NULL COMMENT '状态 1 正常 2 回收站状态',
  `created_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 132 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_photo
-- ----------------------------
INSERT INTO `blog_photo` VALUES (44, 4, '/litao/9e219736-627a-4506-ab73-da7b48f2f82f.jpg', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (46, 4, '/litao/5c0f13d3-c801-4e39-b36e-c98f8a80c874.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (48, 4, '/litao/3e07a660-5101-42cf-b094-8322ac2b9d60.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (49, 4, '/litao/0fc06569-6492-42a0-916b-5d4154b0c75d.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (50, 4, '/litao/c85a8f10-c0c5-45f8-a9c9-6818348cd50d.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (51, 4, '/litao/895c5398-5f21-463b-b869-d12b2685249c.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (52, 4, '/litao/1dd73022-6fb2-48e3-9bcb-5585e9f28497.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (53, 4, '/litao/99ca3fbb-b96e-4297-9cd8-c9476f97b96e.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (56, 4, '/litao/98448eb7-9eb0-4c94-b8d4-91ace35141be.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (57, 4, '/litao/8af1ae63-8ab3-4e2a-9427-95d70e334385.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (58, 4, '/litao/7f869f3a-c85c-4019-a8b3-a8cc51ab0dee.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (59, 4, '/litao/a59aae16-5d35-452a-ad32-07efb80cf11a.png', 1, '2025-12-25 17:15:22', '2025-12-25 17:15:22');
INSERT INTO `blog_photo` VALUES (70, 4, '/litao/d1398e12-e67c-4f9c-b847-8782d232941d.png', 1, '2025-12-25 17:15:23', '2025-12-25 17:15:23');
INSERT INTO `blog_photo` VALUES (71, 4, '/litao/dc46972b-242a-41f2-b6e7-fcd27158c636.png', 1, '2025-12-25 17:15:23', '2025-12-25 17:15:23');
INSERT INTO `blog_photo` VALUES (72, 4, '/litao/cf9cc1d1-cef4-4d24-adf7-54d8c8d4ac84.png', 1, '2025-12-25 17:15:23', '2025-12-25 17:15:23');
INSERT INTO `blog_photo` VALUES (73, 4, '/litao/deb8ebe1-2d22-4e3f-b355-4c2d60ae875c.png', 1, '2025-12-25 17:15:23', '2025-12-25 17:15:23');
INSERT INTO `blog_photo` VALUES (74, 5, '/litao/d83b3930-5ed9-4ad0-b0bc-3932cdc17e27.jpg', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (75, 5, '/litao/5f407332-64a3-440b-9e47-ed31e0a91765.jpg', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (76, 5, '/litao/e69e2118-68a1-4749-aa1c-f2970e888600.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (77, 5, '/litao/e322eb6c-a763-499e-9179-854bab0f6f68.jpg', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (78, 5, '/litao/e978ed53-373e-4a9a-8e8f-a47012522650.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (79, 5, '/litao/acc4fadc-dfe2-4418-a788-59dfdd9b9a9f.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (80, 5, '/litao/2d145415-20bb-4087-ae65-7c97e6508124.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (81, 5, '/litao/6a2f3f12-c6e0-46ee-9dcc-03387b2737ef.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (82, 5, '/litao/76c2b698-5bcb-4c12-b440-adff768038a4.png', 1, '2026-04-28 20:00:07', '2026-04-28 20:00:07');
INSERT INTO `blog_photo` VALUES (83, 5, '/litao/935a4f14-8f05-4645-b4a0-ae0f23ee5475.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (84, 5, '/litao/357800d1-5743-4ffb-bd83-f5156411e4b3.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (85, 5, '/litao/8a249534-4b9d-406c-a059-fd5686cb1c2e.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (86, 5, '/litao/9925ceb5-879c-4c43-9707-a9276589f1a7.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (87, 5, '/litao/17132721-4c5b-49d4-a558-61fd9cc81817.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (88, 5, '/litao/09e481d5-1f2a-4e37-add0-7633ea124ab6.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (89, 5, '/litao/509ecdf8-9c85-401f-ba24-6fc2db6a6892.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (90, 5, '/litao/e49c26a1-a2fa-4105-8954-d41853bdbcd8.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (91, 5, '/litao/5eda1fa5-5e68-4830-8b87-04cc58d72d96.png', 1, '2026-04-28 20:00:08', '2026-04-28 20:00:08');
INSERT INTO `blog_photo` VALUES (92, 2, '/litao/258fbefa-658e-4331-a2fe-a09bef46294c.jpg', 1, '2026-04-28 20:02:14', '2026-04-28 20:02:14');
INSERT INTO `blog_photo` VALUES (93, 2, '/litao/83a3bf61-86dc-4d20-bca4-5114ce49b106.jpg', 1, '2026-04-28 20:02:14', '2026-04-28 20:02:14');
INSERT INTO `blog_photo` VALUES (94, 2, '/litao/39b277e0-e72a-43ad-80ac-824ad5662bd4.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (95, 2, '/litao/d98b4ad3-3c6d-4bee-9f46-20fef1b86fe1.jpg', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (96, 2, '/litao/04af7640-6562-4cb9-b611-d9c30f9c5d9e.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (97, 2, '/litao/f76eeca5-1e2f-4dde-b81b-f60ea30320bc.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (98, 2, '/litao/c83cc10d-3c80-4d63-9e1d-04fd50040e13.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (99, 2, '/litao/3a166056-8065-4d87-89db-802664756d23.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (100, 2, '/litao/1e6f8489-1772-44ec-884f-6b60d41b597b.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (101, 2, '/litao/65b2238e-7cd1-4918-a49a-64f7251e965e.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (102, 2, '/litao/f02ff297-56d9-418a-9c76-29bf2419b6ae.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (103, 2, '/litao/2cfff519-cd58-4aeb-a326-d36dfc75deb4.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (104, 2, '/litao/9d7fe3ec-50b0-4c68-9e2d-dc33357b55ba.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (105, 2, '/litao/4c314fdc-a82b-429e-8c9b-c41946d45908.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (106, 2, '/litao/79e1e858-106d-43fd-970a-49e603212288.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (107, 2, '/litao/df7b989d-322d-495e-9b40-8ab1c9f13df6.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (108, 2, '/litao/48e6cf2e-a0c3-41ac-9c8b-05b2158a4eee.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (109, 2, '/litao/1905e974-fe88-4047-a184-e6ebdb8b249a.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (110, 2, '/litao/6360646b-01c9-41a6-82a7-afca0b009818.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (111, 2, '/litao/932051ab-f941-40e0-bd1b-a2e788e38de0.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (112, 2, '/litao/44b8f9eb-9a1d-426d-b5b4-2d28d61b3ae9.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (113, 2, '/litao/a3bbf2a2-c198-455e-8bf1-d5ef943aa21f.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (114, 2, '/litao/552a7fd4-44fc-4abf-851e-db3a62572def.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (115, 2, '/litao/aafa9a00-7696-47ac-9c73-7104634c442f.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (116, 2, '/litao/52e201b6-30b9-4145-80b5-17f7dcf9668b.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (117, 2, '/litao/2e8a607c-77ff-4548-9beb-789be421c7bb.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (118, 2, '/litao/d5a53178-d660-4426-9cd6-85308ed6c5d6.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (119, 2, '/litao/011afc75-53df-4b39-8071-ad354684c7a1.png', 1, '2026-04-28 20:02:15', '2026-04-28 20:02:15');
INSERT INTO `blog_photo` VALUES (120, 2, '/litao/7978d8d7-15ce-4b88-8722-50873a602719.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (121, 2, '/litao/d6c40a46-e656-416e-9820-02cb82fd0c28.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (122, 2, '/litao/c3b23f15-d41e-49c4-a3e6-40b9d0bae430.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (123, 2, '/litao/0e9e7a6b-e796-4ee7-8dfe-e693b3bcf8c8.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (124, 2, '/litao/b075ee1e-6f80-4b76-8c9d-d4d35735b0a7.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (125, 2, '/litao/879a064d-35ab-4954-933f-360721ca3271.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (126, 2, '/litao/0cf2d419-5b00-4a8d-a53c-c075a5affca0.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (127, 2, '/litao/c8babfa3-12fa-4c7b-a737-0b26a6db3ab4.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (128, 2, '/litao/b94a83fd-4bfb-4799-86ea-579956b8750a.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (129, 2, '/litao/47789cf7-1df5-4733-b885-81ca8e23c86e.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (130, 2, '/litao/10302c8b-a6cb-4849-b5c6-ccb441d0badc.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');
INSERT INTO `blog_photo` VALUES (131, 2, '/litao/84a2defa-9f28-44cc-9104-a0d05064110d.png', 1, '2026-04-28 20:02:16', '2026-04-28 20:02:16');

-- ----------------------------
-- Table structure for blog_photo_album
-- ----------------------------
DROP TABLE IF EXISTS `blog_photo_album`;
CREATE TABLE `blog_photo_album`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `album_name` varchar(26) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '相册名称',
  `description` varchar(55) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '相册描述',
  `created_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `album_cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '相册背景图',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_photo_album
-- ----------------------------
INSERT INTO `blog_photo_album` VALUES (2, '相册2', '1人2', '2025-11-28 15:30:39', '2025-11-28 15:49:05', '/litao/03becc43-c1f8-4747-8fd4-97e39c045dca.jpg');
INSERT INTO `blog_photo_album` VALUES (4, '相册1', '', '2025-12-25 17:15:07', '2025-12-25 17:15:07', '/litao/69c7c630-93bc-46e8-b5f9-281cf235ecf2.png');
INSERT INTO `blog_photo_album` VALUES (5, '111111', '111111111', '2026-03-09 15:33:20', '2026-03-09 15:33:20', '/litao/612d8181-281c-4303-95bc-fb8d8500772a.png');

-- ----------------------------
-- Table structure for blog_routes
-- ----------------------------
DROP TABLE IF EXISTS `blog_routes`;
CREATE TABLE `blog_routes`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `path` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '路由地址',
  `path_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '路由名称',
  `bg_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '背景图片',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_routes
-- ----------------------------
INSERT INTO `blog_routes` VALUES (4, '/home', '首页', '/litao/e8d8e39b-52b4-4380-962f-6a7a485463cd.jpg');
INSERT INTO `blog_routes` VALUES (6, '/archives', '时间轴', '/litao/12992be8-fbea-4616-a2e9-6f294f790071.jpg');

-- ----------------------------
-- Table structure for blog_tag
-- ----------------------------
DROP TABLE IF EXISTS `blog_tag`;
CREATE TABLE `blog_tag`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tag_name` varchar(55) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标签名称',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_tag
-- ----------------------------
INSERT INTO `blog_tag` VALUES (4, 'vue', '2025-11-25 22:07:05', NULL);
INSERT INTO `blog_tag` VALUES (5, 'javascript', '2025-11-26 12:42:15', NULL);
INSERT INTO `blog_tag` VALUES (6, 'axios', '2026-03-25 18:41:54', NULL);
INSERT INTO `blog_tag` VALUES (7, 'css动画', '2026-03-25 18:42:01', NULL);
INSERT INTO `blog_tag` VALUES (8, 'cursor', '2026-03-25 18:42:08', NULL);
INSERT INTO `blog_tag` VALUES (9, 'Docker', '2026-03-25 18:42:13', NULL);

-- ----------------------------
-- Table structure for blog_talk
-- ----------------------------
DROP TABLE IF EXISTS `blog_talk`;
CREATE TABLE `blog_talk`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int NULL DEFAULT NULL COMMENT '发布说说的用户id',
  `content` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '说说内容',
  `status` int NULL DEFAULT 1 COMMENT '说说状态 1 公开 2 私密 3 回收站',
  `is_top` int NULL DEFAULT 2 COMMENT '是否置顶 1 置顶 2 不置顶',
  `like_times` int NULL DEFAULT 0 COMMENT '点赞次数',
  `created_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_top_time`(`status` ASC, `is_top` ASC, `created_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_talk
-- ----------------------------
INSERT INTO `blog_talk` VALUES (1, 1, '24153', 2, 2, 0, '2025-12-02 21:31:52', '2025-12-02 21:53:39');
INSERT INTO `blog_talk` VALUES (2, 1, '252352345', 1, 2, 0, '2025-12-03 10:35:07', '2025-12-03 11:11:09');
INSERT INTO `blog_talk` VALUES (3, 1, '214235', 1, 2, 0, '2025-12-03 10:59:43', '2025-12-03 10:59:43');
INSERT INTO `blog_talk` VALUES (4, 1, '1222', 1, 2, 0, '2025-12-03 11:00:39', '2025-12-03 11:11:02');
INSERT INTO `blog_talk` VALUES (6, 1, '6575865', 1, 2, 0, '2025-12-03 11:05:46', '2025-12-03 11:05:46');
INSERT INTO `blog_talk` VALUES (7, 1, '56uu', 1, 2, 0, '2025-12-03 11:15:51', '2025-12-03 11:15:51');
INSERT INTO `blog_talk` VALUES (8, 1, 'add', 3, 2, 0, '2025-12-03 21:09:52', '2025-12-03 21:56:13');
INSERT INTO `blog_talk` VALUES (9, 8, 'test1', 1, 2, 0, '2026-02-22 12:38:05', '2026-02-22 12:38:05');
INSERT INTO `blog_talk` VALUES (10, 8, 'testtesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttesttes', 1, 2, 0, '2026-04-16 19:52:25', '2026-04-16 19:52:25');

-- ----------------------------
-- Table structure for blog_talk_photo
-- ----------------------------
DROP TABLE IF EXISTS `blog_talk_photo`;
CREATE TABLE `blog_talk_photo`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `talk_id` int NULL DEFAULT NULL COMMENT '说说的id',
  `url` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `created_time` datetime NULL DEFAULT NULL,
  `updated_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_talk_id`(`talk_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of blog_talk_photo
-- ----------------------------
INSERT INTO `blog_talk_photo` VALUES (1, 1, '/litao/2d982fa4-a99c-4b91-ae3f-d9ebb3cbfe5a.jpg', '2025-12-02 21:31:52', '2025-12-02 21:31:52');
INSERT INTO `blog_talk_photo` VALUES (2, 2, '/litao/95d678d8-e835-4f2e-bdb2-0b87e1740dc0.jpg', '2025-12-03 10:35:07', '2025-12-03 10:35:07');
INSERT INTO `blog_talk_photo` VALUES (3, 2, '/litao/4c893baf-f117-4679-abe9-55434d25f025.jpg', '2025-12-03 10:35:07', '2025-12-03 10:35:07');
INSERT INTO `blog_talk_photo` VALUES (4, 3, '/litao/14f0fb05-94a5-49dc-ae48-e814c784dd69.png', '2025-12-03 10:59:43', '2025-12-03 10:59:43');
INSERT INTO `blog_talk_photo` VALUES (5, 4, '/litao/405d26fe-8d26-4bfc-b003-91464c5c32d5.png', '2025-12-03 11:00:39', '2025-12-03 11:00:39');
INSERT INTO `blog_talk_photo` VALUES (7, 6, '/litao/062b6719-cced-4565-a377-50c337f2263a.png', '2025-12-03 11:05:46', '2025-12-03 11:05:46');
INSERT INTO `blog_talk_photo` VALUES (8, 7, '/litao/f18a09c8-2c8f-4f14-a0b6-06ea419e54f6.png', '2025-12-03 11:15:51', '2025-12-03 11:15:51');
INSERT INTO `blog_talk_photo` VALUES (10, 8, '/litao/c281ba55-7a05-4006-b075-b0d569459323.png', '2025-12-03 21:10:18', '2025-12-03 21:10:18');
INSERT INTO `blog_talk_photo` VALUES (11, 9, '/litao/57ea2f36-c85a-45b0-91d0-94919dc15518.png', '2026-02-22 12:38:05', '2026-02-22 12:38:05');
INSERT INTO `blog_talk_photo` VALUES (12, 10, '/litao/3071410b-9d62-4af3-9e1d-3ca32b0a3975.png', '2026-04-16 19:52:26', '2026-04-16 19:52:26');
INSERT INTO `blog_talk_photo` VALUES (13, 10, '/litao/6cf16e5c-7e92-48c7-9172-975af14e75ee.png', '2026-04-16 19:52:26', '2026-04-16 19:52:26');
INSERT INTO `blog_talk_photo` VALUES (14, 10, '/litao/21388d1c-63dd-444c-a37d-b2f47d2643d7.png', '2026-04-16 19:52:26', '2026-04-16 19:52:26');
INSERT INTO `blog_talk_photo` VALUES (15, 10, '/litao/be1927ab-9d83-47eb-ac2a-30088fde5486.png', '2026-04-16 19:52:26', '2026-04-16 19:52:26');
INSERT INTO `blog_talk_photo` VALUES (16, 10, '/litao/f1f4fbc4-4d54-41a9-8d6c-6173305c6ead.jpg', '2026-04-16 19:52:26', '2026-04-16 19:52:26');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID（0=顶级菜单）',
  `menu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '菜单名称',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '前端路由路径',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '前端组件路径',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单图标',
  `perms` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '权限标识（如 article:delete）',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT 'M' COMMENT '类型 M目录 C菜单 B按钮',
  `sort` int NULL DEFAULT 0 COMMENT '排序号',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '状态 0隐藏 1显示',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 203 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, 0, '首页', '/home', NULL, 'iconfont icon-index-copy', NULL, 'M', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (2, 0, '路由背景', '/route', NULL, 'iconfont icon-wenzhangliebiaoxiangqing', NULL, 'M', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (3, 0, '文章', '/article', NULL, 'iconfont icon-wenzhang', NULL, 'M', 3, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (4, 0, '说说', '/talk', NULL, 'iconfont icon-comiisfashuoshuo', NULL, 'M', 4, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (5, 0, '相册', '/photo', NULL, 'iconfont icon-yonghuhoutai_xiangceliebiao', NULL, 'M', 5, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (6, 0, '网站管理', '/site', NULL, 'iconfont icon-wangzhanguanli', NULL, 'M', 6, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (31, 3, '文章列表', '/article/articleList', NULL, 'iconfont icon-wenzhangliebiaoxiangqing', 'article:list', 'C', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (32, 3, '新增文章', '/article/articleAdd', NULL, 'iconfont icon-xinzengwenzhang', 'article:add', 'C', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (33, 3, '标签管理', '/article/labelManagement', NULL, 'iconfont icon-biaoqianguanli', 'tag:list', 'C', 3, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (34, 3, '分类管理', '/article/sortManagement', NULL, 'iconfont icon-fenleiguanli', 'category:list', 'C', 4, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (41, 4, '说说列表', '/talk/list', NULL, 'iconfont icon-wenzhangliebiaoxiangqing', 'talk:list', 'C', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (42, 4, '发布说说', '/talk/push', NULL, 'iconfont icon-xinzengwenzhang', 'talk:add', 'C', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (51, 5, '相册管理', '/photo/photoAlbum', NULL, 'iconfont icon-yonghuhoutai_xiangceliebiao', 'photo:list', 'C', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (61, 6, '网站信息', '/site/siteManagement', NULL, 'iconfont icon-wangzhanguanli', 'site:manage', 'C', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (62, 6, '留言管理', '/site/messageManagement', NULL, 'iconfont icon-pingjia-copy', 'message:list', 'C', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (70, 0, '个人中心', '/center', NULL, 'iconfont icon-gerenzhongxin', NULL, 'M', 7, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (80, 0, '系统管理', '/system', NULL, 'iconfont icon-jiaoseguanli', NULL, 'M', 8, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (81, 80, '用户管理', '/system/user/list', NULL, 'iconfont icon-yonghuguanli', 'system:user:list', 'C', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (82, 80, '角色管理', '/system/role', NULL, 'iconfont icon-jiaoseguanli', 'system:role:list', 'C', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (83, 80, '菜单管理', '/system/menu', NULL, 'iconfont icon-caidanguanli', 'system:menu:list', 'C', 3, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (101, 31, '编辑文章', NULL, NULL, NULL, 'article:edit', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (102, 31, '删除文章', NULL, NULL, NULL, 'article:delete', 'B', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (103, 33, '新增标签', NULL, NULL, NULL, 'tag:add', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (104, 33, '删除标签', NULL, NULL, NULL, 'tag:delete', 'B', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (105, 34, '新增分类', NULL, NULL, NULL, 'category:add', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (106, 34, '删除分类', NULL, NULL, NULL, 'category:delete', 'B', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (107, 41, '删除说说', NULL, NULL, NULL, 'talk:delete', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (108, 51, '上传图片', NULL, NULL, NULL, 'photo:upload', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (109, 51, '删除图片', NULL, NULL, NULL, 'photo:delete', 'B', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (110, 62, '删除留言', NULL, NULL, NULL, 'message:delete', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (111, 81, '新增用户', NULL, NULL, NULL, 'system:user:add', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (112, 81, '编辑用户', NULL, NULL, NULL, 'system:user:edit', 'B', 2, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (113, 81, '删除用户', NULL, NULL, NULL, 'system:user:delete', 'B', 3, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (114, 82, '分配角色权限', NULL, NULL, NULL, 'system:role:assign', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (115, 83, '修改菜单', NULL, NULL, NULL, 'system:menu:edit', 'B', 1, '1', '2026-06-14 23:34:52');
INSERT INTO `sys_menu` VALUES (116, 81, '重置密码', NULL, NULL, NULL, 'system:user:resetPwd', 'B', 4, '1', '2026-06-15 09:03:07');
INSERT INTO `sys_menu` VALUES (121, 82, '新增角色', NULL, NULL, NULL, 'system:role:add', 'B', 2, '1', '2026-06-15 09:17:10');
INSERT INTO `sys_menu` VALUES (122, 82, '编辑角色', NULL, NULL, NULL, 'system:role:edit', 'B', 3, '1', '2026-06-15 09:17:10');
INSERT INTO `sys_menu` VALUES (123, 82, '删除角色', NULL, NULL, NULL, 'system:role:delete', 'B', 4, '1', '2026-06-15 09:17:10');
INSERT INTO `sys_menu` VALUES (124, 83, '新增菜单', NULL, NULL, NULL, 'system:menu:add', 'B', 2, '1', '2026-06-15 09:17:10');
INSERT INTO `sys_menu` VALUES (125, 83, '删除菜单', NULL, NULL, NULL, 'system:menu:delete', 'B', 3, '1', '2026-06-15 09:17:10');
INSERT INTO `sys_menu` VALUES (127, 6, '评论管理', '/site/commentManagement', NULL, 'iconfont icon-filecomments', 'comment:list', 'C', 3, '1', '2026-06-15 13:16:34');
INSERT INTO `sys_menu` VALUES (128, 127, '删除评论', NULL, NULL, NULL, 'comment:delete', 'B', 1, '1', '2026-06-15 13:16:34');
INSERT INTO `sys_menu` VALUES (129, 6, '友链管理', '/site/linkManagement', NULL, 'iconfont icon-wangzhanguanli', 'link:list', 'C', 4, '1', '2026-06-15 21:32:14');
INSERT INTO `sys_menu` VALUES (130, 129, '新增友链', NULL, NULL, NULL, 'link:add', 'B', 1, '1', '2026-06-15 21:32:14');
INSERT INTO `sys_menu` VALUES (131, 129, '编辑友链', NULL, NULL, NULL, 'link:edit', 'B', 2, '1', '2026-06-15 21:32:14');
INSERT INTO `sys_menu` VALUES (132, 129, '删除友链', NULL, NULL, NULL, 'link:delete', 'B', 3, '1', '2026-06-15 21:32:14');
INSERT INTO `sys_menu` VALUES (141, 140, '在线用户', '/monitor/online', NULL, 'iconfont icon-yonghuguanli', 'monitor:online:list', 'C', 1, '1', '2026-06-17 22:00:21');
INSERT INTO `sys_menu` VALUES (142, 141, '踢出用户', NULL, NULL, NULL, 'monitor:online:kick', 'B', 1, '1', '2026-06-17 22:00:21');
INSERT INTO `sys_menu` VALUES (200, 0, '系统监控', '/monitor', NULL, 'iconfont icon-caidanguanli', NULL, 'M', 9, '1', '2026-06-17 22:03:56');
INSERT INTO `sys_menu` VALUES (201, 200, '在线用户', '/monitor/online', NULL, 'iconfont icon-yonghuguanli', 'monitor:online:list', 'C', 1, '1', '2026-06-17 22:03:56');
INSERT INTO `sys_menu` VALUES (202, 201, '踢出用户', NULL, NULL, NULL, 'monitor:online:kick', 'B', 1, '1', '2026-06-17 22:03:56');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色编码（如 admin/user/editor）',
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '角色描述',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '状态 0停用 1正常',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, 'admin', '超级管理员', '拥有系统全部权限', '1', '2026-06-14 23:34:51', NULL);
INSERT INTO `sys_role` VALUES (2, 'user', '普通用户', '前台注册用户，仅基础权限', '1', '2026-06-14 23:34:51', NULL);
INSERT INTO `sys_role` VALUES (3, 'editor', '编辑', '可管理文章和评论，不可管理用户', '1', '2026-06-14 23:34:52', NULL);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_menu_id`(`menu_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 452 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (37, 3, 1);
INSERT INTO `sys_role_menu` VALUES (38, 3, 3);
INSERT INTO `sys_role_menu` VALUES (39, 3, 31);
INSERT INTO `sys_role_menu` VALUES (40, 3, 32);
INSERT INTO `sys_role_menu` VALUES (41, 3, 101);
INSERT INTO `sys_role_menu` VALUES (42, 3, 102);
INSERT INTO `sys_role_menu` VALUES (43, 3, 33);
INSERT INTO `sys_role_menu` VALUES (44, 3, 34);
INSERT INTO `sys_role_menu` VALUES (45, 3, 4);
INSERT INTO `sys_role_menu` VALUES (46, 3, 41);
INSERT INTO `sys_role_menu` VALUES (47, 3, 42);
INSERT INTO `sys_role_menu` VALUES (48, 3, 107);
INSERT INTO `sys_role_menu` VALUES (49, 3, 5);
INSERT INTO `sys_role_menu` VALUES (50, 3, 51);
INSERT INTO `sys_role_menu` VALUES (51, 3, 62);
INSERT INTO `sys_role_menu` VALUES (289, 2, 1);
INSERT INTO `sys_role_menu` VALUES (403, 1, 128);
INSERT INTO `sys_role_menu` VALUES (404, 1, 1);
INSERT INTO `sys_role_menu` VALUES (405, 1, 129);
INSERT INTO `sys_role_menu` VALUES (406, 1, 130);
INSERT INTO `sys_role_menu` VALUES (407, 1, 3);
INSERT INTO `sys_role_menu` VALUES (408, 1, 131);
INSERT INTO `sys_role_menu` VALUES (409, 1, 4);
INSERT INTO `sys_role_menu` VALUES (410, 1, 132);
INSERT INTO `sys_role_menu` VALUES (411, 1, 5);
INSERT INTO `sys_role_menu` VALUES (412, 1, 6);
INSERT INTO `sys_role_menu` VALUES (413, 1, 31);
INSERT INTO `sys_role_menu` VALUES (414, 1, 32);
INSERT INTO `sys_role_menu` VALUES (415, 1, 33);
INSERT INTO `sys_role_menu` VALUES (416, 1, 34);
INSERT INTO `sys_role_menu` VALUES (417, 1, 41);
INSERT INTO `sys_role_menu` VALUES (418, 1, 42);
INSERT INTO `sys_role_menu` VALUES (419, 1, 51);
INSERT INTO `sys_role_menu` VALUES (420, 1, 61);
INSERT INTO `sys_role_menu` VALUES (421, 1, 62);
INSERT INTO `sys_role_menu` VALUES (422, 1, 70);
INSERT INTO `sys_role_menu` VALUES (423, 1, 200);
INSERT INTO `sys_role_menu` VALUES (424, 1, 201);
INSERT INTO `sys_role_menu` VALUES (425, 1, 202);
INSERT INTO `sys_role_menu` VALUES (426, 1, 80);
INSERT INTO `sys_role_menu` VALUES (427, 1, 81);
INSERT INTO `sys_role_menu` VALUES (428, 1, 82);
INSERT INTO `sys_role_menu` VALUES (429, 1, 83);
INSERT INTO `sys_role_menu` VALUES (430, 1, 101);
INSERT INTO `sys_role_menu` VALUES (431, 1, 102);
INSERT INTO `sys_role_menu` VALUES (432, 1, 103);
INSERT INTO `sys_role_menu` VALUES (433, 1, 104);
INSERT INTO `sys_role_menu` VALUES (434, 1, 105);
INSERT INTO `sys_role_menu` VALUES (435, 1, 106);
INSERT INTO `sys_role_menu` VALUES (436, 1, 107);
INSERT INTO `sys_role_menu` VALUES (437, 1, 108);
INSERT INTO `sys_role_menu` VALUES (438, 1, 109);
INSERT INTO `sys_role_menu` VALUES (439, 1, 110);
INSERT INTO `sys_role_menu` VALUES (440, 1, 111);
INSERT INTO `sys_role_menu` VALUES (441, 1, 112);
INSERT INTO `sys_role_menu` VALUES (442, 1, 113);
INSERT INTO `sys_role_menu` VALUES (443, 1, 114);
INSERT INTO `sys_role_menu` VALUES (444, 1, 115);
INSERT INTO `sys_role_menu` VALUES (445, 1, 116);
INSERT INTO `sys_role_menu` VALUES (446, 1, 121);
INSERT INTO `sys_role_menu` VALUES (447, 1, 122);
INSERT INTO `sys_role_menu` VALUES (448, 1, 123);
INSERT INTO `sys_role_menu` VALUES (449, 1, 124);
INSERT INTO `sys_role_menu` VALUES (450, 1, 125);
INSERT INTO `sys_role_menu` VALUES (451, 1, 127);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1);
INSERT INTO `sys_user_role` VALUES (3, 7, 2);
INSERT INTO `sys_user_role` VALUES (4, 8, 2);
INSERT INTO `sys_user_role` VALUES (6, 10, 2);
INSERT INTO `sys_user_role` VALUES (7, 9, 3);
INSERT INTO `sys_user_role` VALUES (9, 6, 1);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '手机号',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '性别-0女-1男-2保密',
  `avatar` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '头像',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '密码',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '状态-0停用-1正常',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '删除标志（0代表存在 1代表删除）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '邮箱',
  `role` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '1:管理员,2:普通用户',
  `create_time` date NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` date NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '19173199464', '1', '/litao/1499eac1-0d0e-41d2-9bdf-681934c77c10.jpg', '$2a$10$8wB2OouoU8vbg7E1RLMPPOMP3DdJKnG1WADk5rfAMtLGhfevfIf5y', '1', '0', '3044146319@qq.com', '1', '2025-11-09', '2026-04-28');
INSERT INTO `user` VALUES (6, 'admin2', NULL, '1', '', '$2a$10$EYXTBiOv1gZaoy/SCNO/KejT08d0WcUwdfm/z4xy4oCmfd54xrNoe', '0', '0', '', '2', '2025-11-09', '2026-06-18');
INSERT INTO `user` VALUES (7, 'admin4', NULL, '1', '', '$2a$10$8wB2OouoU8vbg7E1RLMPPOMP3DdJKnG1WADk5rfAMtLGhfevfIf5y', '1', '0', '', '2', '2025-11-09', '2025-11-10');
INSERT INTO `user` VALUES (8, 'litao', NULL, '1', '', '$2a$10$VUDL4gKru9L7eQ8dNrkcqOUsxcq5coJVUxXaOfk3jqaS6KpViCILK', '1', '0', '', '2', '2025-11-26', NULL);
INSERT INTO `user` VALUES (9, 'litao6', NULL, '1', '', '$2a$10$808xASJlhXipIfCzn.sr7un/SOzqO6MGZZkh4vpmrgUcySrGi05SO', '0', '0', '', NULL, '2026-06-15', '2026-06-18');
INSERT INTO `user` VALUES (10, 'gaojie', NULL, '1', NULL, '$2a$10$JMkuH8dlqWOB95ufXH419OAtsaIGiaRuPkrJEKaCpFgwt.rDqRrI6', '1', '0', NULL, NULL, '2026-06-16', '2026-06-18');
INSERT INTO `user` VALUES (11, 'litao9', NULL, NULL, NULL, '$2a$10$msrdmCp9saOJkW7JdFSbtOChJuuZPget6EJuejkEuHcncyP3FxKHy', '1', '0', NULL, NULL, '2026-06-18', NULL);
INSERT INTO `user` VALUES (12, 'litao10', NULL, NULL, NULL, '$2a$10$ujg2SWMr22YpJv6WDmuOhemBlbhI3X.OSMwbxMrTH2SB5CApNaUXm', '1', '0', NULL, NULL, '2026-06-18', NULL);

SET FOREIGN_KEY_CHECKS = 1;
