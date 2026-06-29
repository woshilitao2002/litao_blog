// 配置服务类，用于加载和管理配置信息
class ConfigService {
  static config = null;

  /**
   * 加载配置文件并设置页面元数据
   */
  static async loadConfig() {
    try {
      // 从config.json加载配置
      const response = await fetch('/config.json');
      if (!response.ok) {
        throw new Error('Failed to load config.json');
      }

      // 解析配置数据
      this.config = await response.json();

      // 设置网页标题
      this.setPageTitle();

      // 设置网页图标
      this.setPageIcon();

      // 设置API基础URL（如果有需要）
      this.setApiBaseUrl();

      console.log('配置加载成功:', this.config);
      return this.config;
    } catch (error) {
      console.error('加载配置文件失败:', error);
      return null;
    }
  }

  /**
   * 设置网页标题
   */
  static setPageTitle() {
    if (this.config?.title) {
      document.title = this.config.title;
    }
  }

  /**
   * 设置网页图标
   */
  static setPageIcon() {
    if (this.config?.icon) {
      // 查找现有的favicon元素
      let favicon = document.querySelector('link[rel="icon"]');

      if (favicon) {
        // 更新现有图标
        favicon.href = this.config.icon;
      } else {
        // 创建新的favicon元素
        favicon = document.createElement('link');
        favicon.rel = 'icon';
        favicon.href = this.config.icon;
        document.head.appendChild(favicon);
      }
    }
  }

  /**
   * 设置API基础URL
   */
  static setApiBaseUrl() {
    if (this.config?.apiBaseUrl) {
      console.log('API基础URL已设置:', this.config.apiBaseUrl);
    }
  }

  /**
   * 获取配置信息
   */
  static getConfig() {
    return this.config;
  }

  /**
   * 更新网页标题（可在页面切换时调用）
   * @param {string} pageTitle - 页面标题
   */
  static updatePageTitle(pageTitle) {
    if (this.config?.title) {
      document.title = pageTitle ? `${pageTitle} - ${this.config.title}` : this.config.title;
    } else {
      document.title = pageTitle || '博客';
    }
  }
}

export default ConfigService;