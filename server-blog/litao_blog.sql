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

 Date: 06/04/2026 16:53:39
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
  `view_times` int NULL DEFAULT NULL COMMENT '访问次数',
  `article_description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文章描述',
  `thumbs_up_times` int NULL DEFAULT NULL COMMENT '文章点赞次数',
  `reading_duration` double NULL DEFAULT NULL COMMENT '文章阅览时长',
  `article_order` int NULL DEFAULT NULL COMMENT '排序 1 最大 往后越小 用于置顶文章的排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_article
-- ----------------------------
INSERT INTO `blog_article` VALUES (17, '从五年规划看“中国之治”', 1, 10, '<p><a href=\"http://theory.people.com.cn/n1/2025/1021/c40531-40586132.html\" target=\"_blank\" style=\"text-align: center;\">深刻认识五年规划彰显的制度优势</a><a href=\"http://opinion.people.com.cn/n1/2025/1106/c1003-40597658.html\" target=\"_blank\" style=\"text-align: center;\">以规划衔接绘就中国式现代化新图景</a><a href=\"http://opinion.people.com.cn/n1/2025/1105/c1003-40596816.html\" target=\"_blank\" style=\"text-align: center;\">五年规划何以世界瞩目</a><a href=\"http://politics.people.com.cn/n1/2025/1019/c461001-40584799.html\" target=\"_blank\" style=\"text-align: center;\">远见与执行力，从“中国规划”看“中国之治”</a><a href=\"http://politics.people.com.cn/n1/2025/1024/c461001-40588282.html\" target=\"_blank\" style=\"text-align: center;\">国际人士从五年规划看中国特色社会主义制度优势</a></p>', '/litao/b538d172-d6d3-46c3-84d8-51c5fb892e00.jpg', 1, 1, 1, '', '2025-12-10 10:23:39', '2025-12-10 10:26:01', NULL, '1111111111', NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (18, '博客开发记录......持续更新', 1, 10, '<h1 style=\"text-align: start;\">最近想做的 ❎</h1><ol><li style=\"text-align: start;\">三方登录</li><li style=\"text-align: start;\">组件代码优化</li></ol><ul><li style=\"text-align: start;\">上传图片组件 增加判断是否应该上传图片的判断 从而达到组件自动上传未上传的图片 直接返回排好序的图片url 降低使用心智负担 之前没写是因为懒</li><li style=\"text-align: start;\">评论组件 优化代码逻辑 把所有的状态管理放在父组件 或者是抽离公共状态管理js 推崇数据单向流动 减少数据双向流动 降低心智负担 音乐播放器的逻辑也应该单独写 然后把应该缓存的数据存到pinia 之前为了方便直接写到了 pinia中 导致迁移音乐组件必须要使用pinia</li><li style=\"text-align: start;\">图片加载指令 优化</li></ul><ol><li style=\"text-align: start;\">优化博客整体布局 博客应该是一个展示文档的网站 当前主题的文档展示部分单个文章太大了 看不到其他文章 背景色也应该不要渐变色 影响阅读</li><li style=\"text-align: start;\">登录注册页面应该做成弹窗 比较友好</li><li style=\"text-align: start;\">由于单页面应用的seo太差 博客前台后续希望能增加Nuxt版</li><li style=\"text-align: start;\">这个博客其实更注重的是前端的内容 所以后端的那些权限管理、系统监控做的相对简单 后续如果想做了就会去做那些方面的内容 目前比较侧重于前端</li></ol><h1 style=\"text-align: start;\">最近在干啥 2024/4/2</h1><p style=\"text-align: start;\">最近在刷算法、看一些vue、微前端、面试的一些书籍 所以没有花很多时间去优化博客 个人想写出好的项目 对项目进行优化 一定是需要丰富的知识作为基础的 多看看这些书籍 我们可以知道代码怎么去设计、优化是合理的</p><h1 style=\"text-align: start;\">最近完成的 24/03/26 ✅</h1><p style=\"text-align: start;\">不知不觉 博客已经运行一年了 服务器也快到期了 续费也续费不起 今天买了一个相同配置的阿里云ECS云服务器 花了两三个把博客迁移过去了 主要花时间的点就是minio的迁移 我是在服务器里找到了minio存储文件的地方 然后把文件整体迁移过去的 不然那么多图片还真不知道咋迁移</p><p style=\"text-align: start;\">最近在刷面试、算法、看vue/微前端相关的书籍 提升自己 所以博客管理的较少 年前事情太多啦 全在工作 天天加班 也是最近轻松一点 博客暂时不能加新东西了 提升自己先</p><h2 style=\"text-align: start;\">动画 ✅</h2><p style=\"text-align: start;\">最近用 IntersectionObserver 简单的写了一个元素出现在视图中的进场动画和退场动画，感觉还行，但是和成熟的动画库比起来差远了。图片加载动画也写了一个指令来显示。<br>2023 年 11 月 1 日 已经该用专业的动画库 gsap 来改进了动画，会丝滑一些。</p><h2 style=\"text-align: start;\">敏感词过滤 ✅</h2><p style=\"text-align: start;\">目前只过滤了几个敏感词，敏感词库太多了，好难整理呀，格式化都快疯了就放弃了。只能说防君子不防小人，请大家善良发言。<br>2023 年 11 月 1 日</p><h2 style=\"text-align: start;\">用户点赞 ✅</h2><p style=\"text-align: start;\">之前：<br>点赞信息目前是存到本地的，但是本地 localStorage 被清空了就没有了，所以后面想把文章、说说点赞加在数据库里，加一个字段保存用户的 id，来判断当前用户是否点赞。<br>现在：<br>点赞功能重做了，使用了表来存，还加了说说的点赞</p><h2 style=\"text-align: start;\">音乐播放器 ✅</h2><p style=\"text-align: start;\">音乐播放器是纯手撸的，功能还很少，后续加一些功能吧，组件代码写的有点不太优雅，可以写一套类似 hooks 来控制的，现在很多逻辑都是写在组件里，想实现随处可用就有点难。</p><h2 style=\"text-align: start;\">留言 ✅</h2><p style=\"text-align: start;\">之前：<br>留言数据库设计的字段太少，可扩展性不高，之前看了一个专门搞设计写的留言(yike)，后续想改成那样<br>现在：<br>已经写好了，哈哈</p><h2 style=\"text-align: start;\">用户登录 ✅</h2><p style=\"text-align: start;\">之前<br>用户登录刚开始写的时候是存在了 ctx.state 下,可以通过 state 直接获取当前的用户信息，但是当多个用户登录的时候就会被挤掉；还可以通过 token 解密来获取用户信息，就需要请求携带 token，token 是可以伪造的，打算后面再加一次密；没有引入安全框架，自己写一套安全逻辑还是太繁琐了，个人觉得 token 就够用了。前端是直接使用的用户 id 来获取用户信息的，之前被同学发现了这个秘密，直接在本地修改用户 id 就可以切换用户了，所以我加了一次密，嘿嘿<br>现在：<br>根据用户 token 来获取用户信息可以解决这个问题，已经解决了</p><h2 style=\"text-align: start;\">9 月 28 日 ✅</h2><p style=\"text-align: start;\">引入 prettier 格式化代码，使代码看起来优美一些<br>引入 eslint 校验代码，确实改了许多写的不好的地方，比如忘记写 key 的情况<br>优化了评论组件，实现了下标的控制，表情改为使用 unicode 编码的表情符号。<br>首页改成了使用了一言 api 的每日一言来获取名言警句。<br><a href=\"https://luckycola.com.cn/public/docs/shares/api/yiyan.html\" target=\"\">官网</a></p><h2 style=\"text-align: start;\">10 月 1 日 ✅</h2><p style=\"text-align: start;\">增加了首次加载的动画，根据开发规范规范了代码<br>可能是 vue3 的版本迭代了，之前的组件自动导入在新版本不支持，也有可能是我下了自动导入插件，我忘记了，就把一些公共组件重新导入了一下(尽量没有使用一些听起来不太规范的方式写代码，这样大家参考我的代码不会遇到太多问题)，可以直接使用我的组件在自己的项目里，只要是技术栈一致，版本没有差一个大版本就行。如果有问题的话，建议去看一看最新的文档的写法，我的博客都快开发一年了，一些框架肯定会有大大小小的更新的。</p><h2 style=\"text-align: start;\">重大 bug 修改记录</h2><h3 style=\"text-align: start;\">7 月</h3><p style=\"text-align: start;\">有童鞋发现了我的用户信息是通过本地的用户 id 去取的，于是便可以通过修改 id 去篡改用户，还好这位善良的童鞋发现了这个 bug，所以我后面对本地用户加了一次密，其实可以通过 token 拿到用户信息的，但是目前这个博客对这方面的需求不是很大，所以咱们就暂时先这样吧。使用 token 去取用户信息其实我有写，但是我去改的话可能还会搞个 token 无感刷新，还没想通这个无感刷新对博客项目的实际帮助，所以就暂时不写。</p><h3 style=\"text-align: start;\">9 月 6 日</h3><p style=\"text-align: start;\">有童鞋在部署博客的时候，使用宝塔面板安装的 pm2 可视化工具部署，明明博客的端口号是 8888，但是 pm2 给识别的却是 3000，我也是百思不得其解，在经过一个上午断断续续的摸鱼测试后发现，是我的教程写的有问题，运行目录不对，宝塔在选择运行文件的时候自动给我们选择了运行目录，其实那个目录是不对的，都怪博主没有认真写文档。（此时我的解决方法就是放弃 pm2 可视化工具，直接使用命令 npm run prd 去运行脚本启动服务，不用管那些乱七八糟的，就是简单粗暴，最能解决问题）<br>但是，这不符合我们洁癖程序员的准则<br>然后我就开始了漫长的测试<br>首先我修改了项目启动文件的位置，改到了最外层，这样 pm2 就可以自动拿到正确的运行目录。<br>但是，当我满怀期待的点击启动以后，还是运行报错，打开报错日志一看，哦.......，原来是数据库没连上，我认认真真检查了.env 下的数据库名称、账号、密码无误后，再次满怀期待地运行项目，还是连不上，wq。<br>最后实在是没办法了，出大招吧，一个点一个点地跟着代码走，终于发现了数据库密码在 pm2 可视化工具去启动的时候，没有了，你敢信，我那么大一串密码，说没有就没有。使用命令行去运行的时候就没事。<br>于是我猜测是数据库密码的命名有冲突，于是就改了一下数据库密码的名称，从 MYSQL_PWD 改为了 MYSQL_PASSWORD，再次运行，wq，连上了，pm2 的端口号也可以和我们配置的端口号对上了，芜湖，起飞。</p><h3 style=\"text-align: start;\">12 月 17 日</h3><p style=\"text-align: start;\">今天做了使用 minio 来进行图片的上传 之前使用的七牛云或者是上传到服务器的指定目录 效果都不是很好 因为服务器文件访问速度有限 就搁置了 后来了解到了 minio 于是就装了一个 minio 上传到 minio 里 minio 也是装在服务器里 只是访问速度很快 做了一下午 效果还不错 以后都不用压缩图片了 之前写压缩是因为七牛云免费的版本传不了太大的 现在自己的服务器 可以适当压缩率低一些<br>优化了后台所有页面的布局 按照填满整个屏幕的规则去填充的 会比之前的好看一些 舒服一些 也不会出现很多内容太多了滚动到很下面去了 直接一个屏幕就能看完</p><p style=\"text-align: start;\"><br></p>', '/litao/17003d3e-886f-43c2-9163-aa2103cee498.jpg', 1, 1, 1, '', '2026-03-25 18:43:52', NULL, NULL, '描述博客的优化史，以及需要优化的事项', NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (19, 'Vue3动态渲染组件$t动态切换时更新失效', 1, 11, '<h2 style=\"text-align: start;\">bug还原</h2><p style=\"text-align: start;\">我们在项目内编写高级组件时，会定义好一个schema，比如很多UI库的表格，可以通过传入columns来进行渲染表格列。<br>我封装的组件则是以以下的配置形式来动态渲染表单</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">{\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  },\n}</code></pre><p style=\"text-align: start;\">那么我们在使用这个schema时，通常是以对象的形式定义为响应式的对象，这样的话，我可以实时的修改配置，组件内也会随之更新，但是国际化切换却有问题，切换中英文的时候，组件的label并没有实时切换，那么这个问题出现的原因就是我们传入的列在传入到下一个组件后 $t 响应式失效了。</p><h2 style=\"text-align: start;\">如何解决</h2><p style=\"text-align: start;\">那么，如何解决呢？<br>其实很简单，很多表格的源码里，传入的schema都是使用箭头函数来传入的，也就是使用schema之前，会使用hooks来传入参数，然后再返回，这里我们既可以对列表进行类型限制(传入泛型)，也可以传入箭头函数，通过计算属性来获得有响应式的 schema ，如果说只是需要解决国际化响应式的问题，那么我们在传入列表schema，使用箭头函数来传入就好了，这样就能保持$t的响应式。</p><p style=\"text-align: start;\">代码如下，组件内也对箭头函数的返回值进行获取就可以了</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">() =&gt; ({\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  })\n}</code></pre><h2 style=\"text-align: start;\">进阶一些的问题</h2><p style=\"text-align: start;\">那么我们顺利的解决了响应式的问题，但是又出现了一个新的情况，就是我的组件内一些选项可能是动态渲染的，比如我要获取人员选择呀、菜单选择之类的，箭头函数的话是不能修改内部的值的，那么我们应该如解决呢？<br>这里我的解决方式是使用 hooks 代码如下</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">import type { Reactive } from \'vue\';\nimport { computed, reactive } from \'vue\';\nimport type { ConfigFormObjectType, Recordable } from \'@/components/advanced/config-form/config-form-type\';\n\ntype FieldsFn&lt;T extends Recordable = Recordable&gt; = () =&gt; ConfigFormObjectType&lt;T&gt;;\n\nfunction useConfigForm&lt;T extends Recordable = Recordable&gt;(fields: FieldsFn&lt;T&gt;) {\n  // 既要 响应式(reactive) 又要 国际化的响应式(箭头函数 + computed)\n  const formFields = computed&lt;Reactive&lt;ConfigFormObjectType&lt;T&gt;&gt;&gt;(() =&gt; reactive(fields()));\n  return formFields;\n}\n\nexport { useConfigForm };</code></pre><p style=\"text-align: start;\">hooks 使用方式</p><p style=\"text-align: start;\">ts 复制代码 </p><pre><code class=\"language-ts\">const formFields = useConfigForm&lt;Model&gt;(() =&gt; ({\n  name: {\n    key: \'name\',\n    label: $t(\'page.manage.dept.name\'),\n    type: \'Input\',\n    required: true,\n    props: {\n      maxlength: 20,\n      \'show-count\': true,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.dept.name\')\n    }\n  },\n  order: {\n    key: \'order\',\n    label: $t(\'page.manage.common.order\'),\n    type: \'InputNumber\',\n    props: {\n      min: 1,\n      max: 9999,\n      placeholder: $t(\'common.pleaseEnter\') + $t(\'page.manage.common.order\')\n    }\n  },\n})</code></pre><p style=\"text-align: start;\">这样即对用户传入的箭头函数进行了计算属性，也保持了原来schema的响应式，完美的解决了schema的响应式问题和国际化$t的响应式问题。<br>这里返回的是响应式的 formFields，可以实时的对formFields内的数据进行修改，修改后也能响应式的更新到组件内部。</p><p style=\"text-align: start;\">你们还有更好的解决方式吗？欢迎评论</p><p><br></p>', '/litao/99fa8d64-8828-4ef4-8d94-90fb9fd7a379.jpg', 1, 1, 1, '', '2026-03-25 18:47:46', NULL, NULL, '封装的高级组件，组件内部$t渲染的label在切换国际化时响应式失效，不能实时更新', NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (20, '如何处理Promise.reject返回的数据', 1, 11, '<p style=\"text-align: start;\">通常我们的项目里都会封装axios 而比较重要的则是如何拦截axios的返回值 对返回值进行过滤后 再返回给我们的请求方法 这样的好处是可以对返回值进行一次预处理 或者是全局处理等</p><p style=\"text-align: start;\">而最近我在使用项目里二次封装的axios时 遇到了一个问题 代码如下</p><pre><code class=\"language-js\">// 添加响应拦截器\nhttp.interceptors.response.use(\n  function (response) {\n    return response.data;\n  },\n  function (error) {\n    return Promise.reject(error);\n  }\n);</code></pre><p style=\"text-align: start;\">上面是简化过的代码 就是在进行响应拦截时 我们遇到正常的请求 是直接返回 response.data 从而我们可以在 .then 回调里拿到返回的数据 但是当后端报错了 走 error 回调的时候 我们返回的是 一个Premise.rejcet(error) 我们无法通过.then获取到返回的数据<br>有这样一个场景 如果我们是点击保存的时候 给按钮增加了一个loading效果 那我们怎么知道后端报错了 然后关闭loading呢 我去 MDN官方文档上看了Promise的使用方法 <a href=\"https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Global_Objects/Promise/reject\" target=\"\">Promise.reject</a> 原来使用 .catch方法就可以捕获到reject返回的错误 一直没有处理过类似的问题 所以一直不知道这个使用方式 说起来挺尴尬的 公司里大部分人都不知道可以这样</p><p style=\"text-align: start;\">其实后端报错不应该返回 status = 500 因为那种保存报错不是 服务器/后端代码 的错误 而是后端在校验数据时抛出的错误 后端图方便 直接抛的是全局异常 并没有定义规范的 code 和错误信息去抛出 而是直接暴力抛出全局异常 这样的异常http状态是 500 对前端非常不友好 因为 我们需要去 .catch 才能捕获到异常<br>而如果接口返回 http状态是 200 且定义了 错误 code 和错误信息 我们只需要在 .then 方法里去判断code即可</p><p style=\"text-align: start;\">实际上 http 状态是 500 这种错误应该是服务端代码写的有问题 正常的错误提示不应该用 500 的状态 应该使用错误code 和提示信息 不过能学习到 promise.catch方法还是挺开心的</p><p><br></p>', '/litao/673453ca-e24b-4692-b6cc-eaa0b83a5164.jpg', 2, 1, 1, '', '2026-03-25 18:53:15', NULL, NULL, '本文讲述了我在工作中使用Promise时遇到的问题', NULL, NULL, NULL);
INSERT INTO `blog_article` VALUES (21, 'vue2/3如何快速重置表单数据', 1, 11, '# vue2 中的解决方案\n\n```js\nexport default {\n  data() {\n    return {\n      formData: {\n        name: \"\",\n      },\n    };\n  },\n  methods: {\n    clearFormData() {\n      //    1、Object.assign 合并初始对象的属性\n      Object.assign(this.formData, this.$options.data().formData);\n      //    2、或者 直接等于也可以\n      this.formData = this.$options.data().formData;\n    },\n  },\n};\n```\n\n原理：\n因为 data 是一个函数 vue 将 data 函数赋值在$options上 所以在调用 this.$options.data() 获取到的数据是函数的返回值 由于函数存在闭包的特性 所以返回的数据是新的一份值 也就是初始值\n\n# vue3 中的解决方案\n\n1、函数方案 利用闭包的特性\n\n```js\nconst originData = () => ({\n  name: \"\",\n});\nconst formData = reactive(originData());\n\nconst clearFormData = () => {\n  Object.assign(formData, originData());\n};\n```\n', '/litao/a66afe37-dcaf-4286-8653-8d694e4b4f80.png', 2, 1, 1, '', '2026-04-01 15:26:41', NULL, NULL, '111111111', NULL, NULL, NULL);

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
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_article_tag
-- ----------------------------
INSERT INTO `blog_article_tag` VALUES (27, 17, 4, '2025-12-10 10:26:01', NULL);
INSERT INTO `blog_article_tag` VALUES (28, 17, 5, '2025-12-10 10:26:01', NULL);
INSERT INTO `blog_article_tag` VALUES (29, 18, 6, '2026-03-25 18:43:52', NULL);
INSERT INTO `blog_article_tag` VALUES (30, 18, 5, '2026-03-25 18:43:52', NULL);
INSERT INTO `blog_article_tag` VALUES (31, 19, 5, '2026-03-25 18:47:46', NULL);
INSERT INTO `blog_article_tag` VALUES (32, 19, 6, '2026-03-25 18:47:46', NULL);
INSERT INTO `blog_article_tag` VALUES (33, 20, 6, '2026-03-25 18:53:15', NULL);
INSERT INTO `blog_article_tag` VALUES (34, 20, 5, '2026-03-25 18:53:15', NULL);
INSERT INTO `blog_article_tag` VALUES (35, 21, 4, '2026-04-01 15:26:41', NULL);
INSERT INTO `blog_article_tag` VALUES (36, 21, 6, '2026-04-01 15:26:41', NULL);
INSERT INTO `blog_article_tag` VALUES (37, 21, 7, '2026-04-01 15:26:41', NULL);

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
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_category
-- ----------------------------
INSERT INTO `blog_category` VALUES (10, 'java1', '2025-11-25 21:08:39', NULL);
INSERT INTO `blog_category` VALUES (11, '前端', '2025-11-26 12:42:08', NULL);

-- ----------------------------
-- Table structure for blog_comment
-- ----------------------------
DROP TABLE IF EXISTS `blog_comment`;
CREATE TABLE `blog_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID',
  `type` int NOT NULL DEFAULT 1 COMMENT '评论类型：1-文章评论',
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
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_comment
-- ----------------------------
INSERT INTO `blog_comment` VALUES (1, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '11', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:27:36', '2026-04-05 14:27:36');
INSERT INTO `blog_comment` VALUES (2, 1, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', '2324', 4, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:27:39', '2026-04-05 14:27:39');
INSERT INTO `blog_comment` VALUES (3, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '11', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:27:58', '2026-04-05 14:27:58');
INSERT INTO `blog_comment` VALUES (4, 3, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', '22', 1, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:30:06', '2026-04-05 14:30:06');
INSERT INTO `blog_comment` VALUES (5, 3, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', '111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:37:03', '2026-04-05 14:37:03');
INSERT INTO `blog_comment` VALUES (6, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '1111111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:37:54', '2026-04-05 14:37:54');
INSERT INTO `blog_comment` VALUES (7, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '1111111111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:37:56', '2026-04-05 14:37:56');
INSERT INTO `blog_comment` VALUES (8, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '11111111111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:37:58', '2026-04-05 14:37:58');
INSERT INTO `blog_comment` VALUES (9, NULL, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', NULL, NULL, NULL, '1111111111', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:37:59', '2026-04-05 14:37:59');
INSERT INTO `blog_comment` VALUES (10, 4, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', '11', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:46:20', '2026-04-05 14:46:20');
INSERT INTO `blog_comment` VALUES (11, 2, 1, 18, 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', 1, '访客', 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp', '123', 0, '0:0:0:0:0:0:0:1', NULL, '2026-04-05 14:46:28', '2026-04-05 14:46:28');

-- ----------------------------
-- Table structure for blog_message
-- ----------------------------
DROP TABLE IF EXISTS `blog_message`;
CREATE TABLE `blog_message` (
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
) ENGINE = InnoDB AUTO_INCREMENT = 3695 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '留言板' ROW_FORMAT = Dynamic;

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
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_config
-- ----------------------------
INSERT INTO `blog_config` VALUES (1, '李韬的个人博客3', '佳宝给我擦皮鞋', 'https://gitee.com/mylitaoaa', 'https://account.bilibili.com/account/home?spm_id_from=333.1007.0.0', 'https://github.com/', '/litao/bee3484e-0da2-4398-a53e-add9c06be4da.jpg', '/litao/74002972-258b-4a78-b85c-4b9044383256.jpg', '无', '随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写\n随便写写', '2025-10-10 16:53:43', '2026-03-26 16:53:47', '/litao/9d5479eb-aaf6-46f8-adb0-38aab2d729d4.jpg', '/litao/b089bef5-68a7-4dcb-9a96-f02daf112448.jpg');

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
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_like
-- ----------------------------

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
) ENGINE = InnoDB AUTO_INCREMENT = 74 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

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
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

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
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_routes
-- ----------------------------
INSERT INTO `blog_routes` VALUES (4, '/home', '首页', '/litao/e8d8e39b-52b4-4380-962f-6a7a485463cd.jpg');
INSERT INTO `blog_routes` VALUES (5, '/archives', '时间轴', '/litao/180bf1ac-ccc0-45f2-9d6f-7836a537321c.jpg');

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
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of blog_tag
-- ----------------------------
INSERT INTO `blog_tag` VALUES (4, 'vue2', '2025-11-25 22:07:05', NULL);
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
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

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
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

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
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '19173199464', '1', '/litao/e28d4cfd-8f89-4f0b-b700-8ecae258a071.jpg', '$2a$10$shoufDzNINyl1Nzh3uf.veXYGU.OPCuDrg40PKirmhS9dkiW.AgI6', '1', '0', '3044146319@qq.com', '1', '2025-11-09', '2025-12-24');
INSERT INTO `user` VALUES (6, 'admin2', NULL, '1', '', '$2a$10$Zz.V30sWqm.5XPdqRPtDae/u2D/UxIA1/oA.dRiaqpIDMFKbeoN0G', '1', '0', '', '2', '2025-11-09', '2025-11-10');
INSERT INTO `user` VALUES (7, 'admin4', NULL, '1', '', '$2a$10$Zz.V30sWqm.5XPdqRPtDae/u2D/UxIA1/oA.dRiaqpIDMFKbeoN0G', '1', '0', '', '2', '2025-11-09', '2025-11-10');
INSERT INTO `user` VALUES (8, 'litao', NULL, '1', '', '$2a$10$7nBsKpLD7qWXOUDt5IfZcePqkhj/AwZnsdwm0tHEGeu433MLOWI5O', '1', '0', '', '2', '2025-11-26', NULL);

SET FOREIGN_KEY_CHECKS = 1;
