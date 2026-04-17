package com.recruit.common.annotation;

import java.lang.annotation.*;

/**
 * 匿名访问注解，标注此注解的方法或类无需登录即可访问
 *
 * @author Recruit
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Anonymous {
}
