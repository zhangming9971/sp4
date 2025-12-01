package org.co.controller.api.h5;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresLogin;
import org.co.service.config.ConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * H5配置控制器
 * 提供H5前端所需的所有配置信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/h5/config")
public class H5ConfigController {
    
    @Autowired
    private ConfigService configService;
    
    /**
     * 获取完整配置（已登录用户返回合并配置）
     * 
     * @return 完整配置
     */
    @GetMapping("/full")
    public BaseResponse<Map<String, Object>> getFullConfig(
            @RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> config = new HashMap<>();
        
        // 基础配置
        Map<String, Object> baseConfig = getBaseConfigInternal();
        config.put("baseConfig", baseConfig);
        
        // Logo配置
        Map<String, Object> logoConfig = getLogoConfigInternal();
        config.put("logoConfig", logoConfig);
        
        // Banner配置
        Map<String, Object> bannerConfig = getBannerConfigInternal();
        config.put("bannerConfig", bannerConfig);
        
        // 首页金刚区配置
        Map<String, Object> homeGridConfig = getHomeGridConfigInternal();
        config.put("homeGridConfig", homeGridConfig);
        
        // 个人中心金刚区配置
        Map<String, Object> profileGridConfig = getProfileGridConfigInternal();
        config.put("profileGridConfig", profileGridConfig);
        
        // Tab配置
        Map<String, Object> tabConfig = getTabConfigInternal();
        config.put("tabConfig", tabConfig);
        
        // 个人中心配置
        Map<String, Object> profileConfig = getProfileConfigInternal();
        config.put("profileConfig", profileConfig);
        
        // 系统设置菜单配置
        Map<String, Object> systemMenuConfig = getSystemMenuConfigInternal();
        config.put("systemMenuConfig", systemMenuConfig);
        
        // 主题配置
        Map<String, Object> themeConfig = getThemeConfigInternal();
        config.put("themeConfig", themeConfig);
        
        return BaseResponse.success(config);
    }
    
    /**
     * 获取默认配置
     * 
     * @return 默认配置
     */
    @GetMapping("/default")
    public BaseResponse<Map<String, Object>> getDefaultConfig() {
        return getFullConfig(null);
    }
    
    /**
     * 获取基础配置
     * 
     * @return 基础配置
     */
    @GetMapping("/base")
    public BaseResponse<Map<String, Object>> getBaseConfig() {
        return BaseResponse.success(getBaseConfigInternal());
    }
    
    /**
     * 获取Logo配置
     * 
     * @return Logo配置
     */
    @GetMapping("/logo")
    public BaseResponse<Map<String, Object>> getLogoConfig() {
        return BaseResponse.success(getLogoConfigInternal());
    }
    
    /**
     * 获取Banner配置
     * 
     * @return Banner配置
     */
    @GetMapping("/banner")
    public BaseResponse<Map<String, Object>> getBannerConfig() {
        return BaseResponse.success(getBannerConfigInternal());
    }
    
    /**
     * 获取首页金刚区配置
     * 
     * @return 首页金刚区配置
     */
    @GetMapping("/home-grid")
    public BaseResponse<Map<String, Object>> getHomeGridConfig() {
        return BaseResponse.success(getHomeGridConfigInternal());
    }
    
    /**
     * 获取个人中心金刚区配置
     * 
     * @return 个人中心金刚区配置
     */
    @GetMapping("/profile-grid")
    public BaseResponse<Map<String, Object>> getProfileGridConfig() {
        return BaseResponse.success(getProfileGridConfigInternal());
    }
    
    /**
     * 获取Tab配置
     * 
     * @return Tab配置
     */
    @GetMapping("/tab")
    public BaseResponse<Map<String, Object>> getTabConfig() {
        return BaseResponse.success(getTabConfigInternal());
    }
    
    /**
     * 获取个人中心配置
     * 
     * @return 个人中心配置
     */
    @GetMapping("/profile")
    public BaseResponse<Map<String, Object>> getProfileConfig() {
        return BaseResponse.success(getProfileConfigInternal());
    }
    
    /**
     * 获取系统设置菜单配置
     * 
     * @return 系统设置菜单配置
     */
    @GetMapping("/system-menu")
    public BaseResponse<Map<String, Object>> getSystemMenuConfig() {
        return BaseResponse.success(getSystemMenuConfigInternal());
    }
    
    /**
     * 获取系统配置
     * 
     * @return 系统配置
     */
    @GetMapping("/system")
    public BaseResponse<Map<String, Object>> getSystemConfig() {
        Map<String, Object> systemConfig = new HashMap<>();
        systemConfig.put("title", configService.getConfig("h5.system.title", String.class, "H5应用"));
        systemConfig.put("version", configService.getConfig("h5.system.version", String.class, "1.0.0"));
        systemConfig.put("description", configService.getConfig("h5.system.description", String.class, "基于Vue3的H5应用"));
        return BaseResponse.success(systemConfig);
    }
    
    /**
     * 获取登录配置
     * 
     * @return 登录配置
     */
    @GetMapping("/login")
    public BaseResponse<Map<String, Object>> getLoginConfig() {
        Map<String, Object> loginConfig = new HashMap<>();
        loginConfig.put("enablePasswordLogin", configService.getConfig("h5.login.enablePasswordLogin", Boolean.class, true));
        loginConfig.put("enableSmsLogin", configService.getConfig("h5.login.enableSmsLogin", Boolean.class, false));
        loginConfig.put("enableEmailLogin", configService.getConfig("h5.login.enableEmailLogin", Boolean.class, false));
        loginConfig.put("enableUsernameLogin", configService.getConfig("h5.login.enableUsernameLogin", Boolean.class, true));
        return BaseResponse.success(loginConfig);
    }
    
    /**
     * 获取注册配置
     * 
     * @return 注册配置
     */
    @GetMapping("/register")
    public BaseResponse<Map<String, Object>> getRegisterConfig() {
        Map<String, Object> registerConfig = new HashMap<>();
        registerConfig.put("enableUsernameRegister", configService.getConfig("h5.register.enableUsernameRegister", Boolean.class, true));
        registerConfig.put("enableEmailRegister", configService.getConfig("h5.register.enableEmailRegister", Boolean.class, false));
        registerConfig.put("enablePhoneRegister", configService.getConfig("h5.register.enablePhoneRegister", Boolean.class, false));
        registerConfig.put("enableVerificationCode", configService.getConfig("h5.register.enableVerificationCode", Boolean.class, false));
        registerConfig.put("enableAgentInviteCode", configService.getConfig("h5.register.enableAgentInviteCode", Boolean.class, false));
        return BaseResponse.success(registerConfig);
    }
    
    /**
     * 获取验证方式配置
     * 
     * @return 验证方式配置
     */
    @GetMapping("/verification")
    public BaseResponse<Map<String, Object>> getVerificationConfig() {
        Map<String, Object> verificationConfig = new HashMap<>();
        verificationConfig.put("registerCodeType", configService.getConfig("h5.verification.registerCodeType", String.class, "sms"));
        verificationConfig.put("loginCodeType", configService.getConfig("h5.verification.loginCodeType", String.class, "sms"));
        verificationConfig.put("resetPasswordCodeType", configService.getConfig("h5.verification.resetPasswordCodeType", String.class, "sms"));
        return BaseResponse.success(verificationConfig);
    }
    
    /**
     * 获取登录页面配置
     * 
     * @return 登录页面配置
     */
    @GetMapping("/login-page")
    public BaseResponse<Map<String, Object>> getLoginPageConfig() {
        Map<String, Object> loginPageConfig = new HashMap<>();
        loginPageConfig.put("logoUrl", configService.getConfig("h5.login.logoUrl", String.class, ""));
        loginPageConfig.put("backgroundImageUrl", configService.getConfig("h5.login.backgroundImageUrl", String.class, ""));
        loginPageConfig.put("backgroundColor", configService.getConfig("h5.login.backgroundColor", String.class, ""));
        loginPageConfig.put("showLogo", configService.getConfig("h5.login.showLogo", Boolean.class, true));
        return BaseResponse.success(loginPageConfig);
    }
    
    /**
     * 获取注册页面配置
     * 
     * @return 注册页面配置
     */
    @GetMapping("/register-page")
    public BaseResponse<Map<String, Object>> getRegisterPageConfig() {
        Map<String, Object> registerPageConfig = new HashMap<>();
        registerPageConfig.put("logoUrl", configService.getConfig("h5.register.logoUrl", String.class, ""));
        registerPageConfig.put("backgroundImageUrl", configService.getConfig("h5.register.backgroundImageUrl", String.class, ""));
        registerPageConfig.put("backgroundColor", configService.getConfig("h5.register.backgroundColor", String.class, ""));
        registerPageConfig.put("showLogo", configService.getConfig("h5.register.showLogo", Boolean.class, true));
        return BaseResponse.success(registerPageConfig);
    }
    
    /**
     * 获取主题配置
     * 
     * @return 主题配置
     */
    @GetMapping("/theme")
    public BaseResponse<Map<String, Object>> getThemeConfig() {
        return BaseResponse.success(getThemeConfigInternal());
    }
    
    /**
     * 获取协议配置
     * 
     * @return 协议配置
     */
    @GetMapping("/agreement")
    public BaseResponse<Map<String, Object>> getAgreementConfig() {
        Map<String, Object> agreementConfig = new HashMap<>();
        
        // 用户协议
        Map<String, Object> userAgreement = new HashMap<>();
        userAgreement.put("title", configService.getConfig("h5.agreement.userAgreement.title", String.class, "用户协议"));
        userAgreement.put("content", configService.getConfig("h5.agreement.userAgreement.content", String.class, ""));
        userAgreement.put("url", configService.getConfig("h5.agreement.userAgreement.url", String.class, "/agreement/user"));
        agreementConfig.put("userAgreement", userAgreement);
        
        // 隐私政策
        Map<String, Object> privacyPolicy = new HashMap<>();
        privacyPolicy.put("title", configService.getConfig("h5.agreement.privacyPolicy.title", String.class, "隐私政策"));
        privacyPolicy.put("content", configService.getConfig("h5.agreement.privacyPolicy.content", String.class, ""));
        privacyPolicy.put("url", configService.getConfig("h5.agreement.privacyPolicy.url", String.class, "/agreement/privacy"));
        agreementConfig.put("privacyPolicy", privacyPolicy);
        
        // 协议要求
        agreementConfig.put("requireAgreementOnRegister", configService.getConfig("h5.agreement.requireAgreementOnRegister", Boolean.class, true));
        agreementConfig.put("requireAgreementOnLogin", configService.getConfig("h5.agreement.requireAgreementOnLogin", Boolean.class, false));
        agreementConfig.put("displayMode", configService.getConfig("h5.agreement.displayMode", String.class, "checkbox"));
        
        return BaseResponse.success(agreementConfig);
    }
    
    // 私有辅助方法
    
    private Map<String, Object> getBaseConfigInternal() {
        Map<String, Object> baseConfig = new HashMap<>();
        baseConfig.put("appName", configService.getConfig("h5.app.name", String.class, "H5应用"));
        baseConfig.put("appVersion", configService.getConfig("h5.app.version", String.class, "1.0.0"));
        baseConfig.put("appDescription", configService.getConfig("h5.app.description", String.class, "基于Vue3的H5应用"));
        return baseConfig;
    }
    
    private Map<String, Object> getLogoConfigInternal() {
        Map<String, Object> logoConfig = new HashMap<>();
        logoConfig.put("url", configService.getConfig("h5.logo.url", String.class, ""));
        logoConfig.put("width", configService.getConfig("h5.logo.width", Integer.class, 100));
        logoConfig.put("height", configService.getConfig("h5.logo.height", Integer.class, 100));
        logoConfig.put("position", configService.getConfig("h5.logo.position", String.class, "center"));
        return logoConfig;
    }
    
    private Map<String, Object> getBannerConfigInternal() {
        Map<String, Object> bannerConfig = new HashMap<>();
        bannerConfig.put("items", configService.getConfig("h5.banner.items", java.util.List.class, new java.util.ArrayList<>()));
        bannerConfig.put("autoplay", configService.getConfig("h5.banner.autoplay", Boolean.class, true));
        bannerConfig.put("interval", configService.getConfig("h5.banner.interval", Integer.class, 3000));
        bannerConfig.put("indicator", configService.getConfig("h5.banner.indicator", Boolean.class, true));
        return bannerConfig;
    }
    
    private Map<String, Object> getHomeGridConfigInternal() {
        Map<String, Object> gridConfig = new HashMap<>();
        gridConfig.put("items", configService.getConfig("h5.home.grid.items", java.util.List.class, new java.util.ArrayList<>()));
        gridConfig.put("columns", configService.getConfig("h5.home.grid.columns", Integer.class, 4));
        return gridConfig;
    }
    
    private Map<String, Object> getProfileGridConfigInternal() {
        Map<String, Object> gridConfig = new HashMap<>();
        gridConfig.put("items", configService.getConfig("h5.profile.grid.items", java.util.List.class, new java.util.ArrayList<>()));
        gridConfig.put("columns", configService.getConfig("h5.profile.grid.columns", Integer.class, 4));
        return gridConfig;
    }
    
    private Map<String, Object> getTabConfigInternal() {
        Map<String, Object> tabConfig = new HashMap<>();
        tabConfig.put("items", configService.getConfig("h5.tab.items", java.util.List.class, getDefaultTabItems()));
        tabConfig.put("position", configService.getConfig("h5.tab.position", String.class, "bottom"));
        return tabConfig;
    }
    
    private Map<String, Object> getProfileConfigInternal() {
        Map<String, Object> profileConfig = new HashMap<>();
        profileConfig.put("showAvatar", configService.getConfig("h5.profile.showAvatar", Integer.class, 1));
        profileConfig.put("avatarSize", configService.getConfig("h5.profile.avatarSize", Integer.class, 60));
        profileConfig.put("avatarBorderRadius", configService.getConfig("h5.profile.avatarBorderRadius", Integer.class, 8));
        profileConfig.put("showUsername", configService.getConfig("h5.profile.showUsername", Integer.class, 1));
        profileConfig.put("showUserId", configService.getConfig("h5.profile.showUserId", Integer.class, 1));
        profileConfig.put("showMemberLevel", configService.getConfig("h5.profile.showMemberLevel", Integer.class, 1));
        profileConfig.put("menuList", configService.getConfig("h5.profile.menuList", java.util.List.class, new java.util.ArrayList<>()));
        return profileConfig;
    }
    
    private Map<String, Object> getSystemMenuConfigInternal() {
        Map<String, Object> systemMenuConfig = new HashMap<>();
        systemMenuConfig.put("showSystemMenu", configService.getConfig("h5.systemMenu.showSystemMenu", Integer.class, 1));
        systemMenuConfig.put("menuList", configService.getConfig("h5.systemMenu.menuList", java.util.List.class, new java.util.ArrayList<>()));
        return systemMenuConfig;
    }
    
    private Map<String, Object> getThemeConfigInternal() {
        Map<String, Object> themeConfig = new HashMap<>();
        themeConfig.put("fontFamily", configService.getConfig("h5.theme.fontFamily", String.class, "-apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, \"Helvetica Neue\", Arial, sans-serif"));
        themeConfig.put("fontSize", configService.getConfig("h5.theme.fontSize", Integer.class, 14));
        themeConfig.put("primaryColor", configService.getConfig("h5.theme.primaryColor", String.class, "#1989fa"));
        themeConfig.put("secondaryColor1", configService.getConfig("h5.theme.secondaryColor1", String.class, "#07c160"));
        themeConfig.put("secondaryColor2", configService.getConfig("h5.theme.secondaryColor2", String.class, "#ff976a"));
        return themeConfig;
    }
    
    private java.util.List<Map<String, Object>> getDefaultTabItems() {
        java.util.List<Map<String, Object>> items = new java.util.ArrayList<>();
        
        Map<String, Object> home = new HashMap<>();
        home.put("name", "首页");
        home.put("nameKey", "home");
        home.put("icon", "home-o");
        home.put("path", "/home");
        items.add(home);
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", "我的");
        profile.put("nameKey", "profile");
        profile.put("icon", "user-o");
        profile.put("path", "/profile");
        items.add(profile);
        
        return items;
    }
}

