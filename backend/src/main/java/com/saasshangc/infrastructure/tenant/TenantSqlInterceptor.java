package com.saasshangc.infrastructure.tenant;

import java.util.Properties;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;

/**
 * 执行业务 Mapper 前强制存在租户上下文（平台级 Mapper 包路径除外）。
 */
@Component
@Intercepts({
  @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
  @Signature(type = Executor.class, method = "query", args = {
      MappedStatement.class, Object.class,
      org.apache.ibatis.session.RowBounds.class,
      org.apache.ibatis.session.ResultHandler.class
  })
})
public class TenantSqlInterceptor implements Interceptor {

  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
    String msId = ms.getId();
    if (msId.contains(".persistence.mybatis.platform.")) {
      return invocation.proceed();
    }
    if (msId.contains(".persistence.mybatis.")) {
      TenantContextHolder.requireTenantId();
    }
    return invocation.proceed();
  }

  @Override
  public Object plugin(Object target) {
    return Plugin.wrap(target, this);
  }

  @Override
  public void setProperties(Properties properties) {
    // no-op
  }
}