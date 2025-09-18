package com.example.AidLink.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@SuppressWarnings("null")
public class WebConfig implements WebMvcConfigurer {

	@Autowired
	private JwtInterceptor jwtInterceptor;

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		// 添加JWT攔截器，並設置白名單路徑
		registry.addInterceptor(jwtInterceptor)
				.addPathPatterns("/**")
				.excludePathPatterns(
						"/api/public/**",
						"/captcha/**", // 驗證碼相關端點
						"/auth/**",
						"/css/**",
						"/js/**",
						"/images/**",
						"/admin/event/event_image/**",
						"/email/**",
						"/register",
						"/demand/all", // 公開的需求列表
						"/demand/public/**", // 其他公開的需求相關端點
						"/items/public/**", // 公開的物品相關端點
						"/event/public/**", // 公開的事件相關端點
						"/user/volunteer/list", // 公開的志工招募
						"/user/event/**", // 公開的公益活動
						"/user/event/{id}",
						"/user/volunteer/{id}",
						"/admin/event/{eventId}/export");
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**")
				.allowedOrigins("http://localhost:5173","http://www.aid.com.tw:5173","http://172.20.10.2:5173")
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				.allowedHeaders("*")
				.allowCredentials(true);
	}
}
