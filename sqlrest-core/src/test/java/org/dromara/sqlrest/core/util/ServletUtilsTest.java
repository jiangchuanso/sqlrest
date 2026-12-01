// Copyright tang.  All rights reserved.
// https://gitee.com/inrgihc/sqlrest
//
// Use of this source code is governed by a BSD-style license
//
// Author: tang (inrgihc@126.com)
// Date : 2026/10/29
// Location: beijing , china
/////////////////////////////////////////////////////////////
package org.dromara.sqlrest.core.util;

import java.lang.reflect.Proxy;
import javax.servlet.http.HttpServletRequest;
import org.junit.After;
import org.junit.Test;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.Assert.assertEquals;

public class ServletUtilsTest {

  @After
  public void clearRequest() {
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  public void getIpAddrUsesFirstNonUnknownForwardedValue() {
    setRequest(" unknown, 203.0.113.1, 192.0.2.2 ", "198.51.100.3");
    assertEquals("203.0.113.1", ServletUtils.getIpAddr());
  }

  @Test
  public void getIpAddrFallsBackWhenForwardedValuesAreEmptyOrUnknown() {
    setRequest(" unknown, , UNKNOWN ", "198.51.100.3");
    assertEquals("198.51.100.3", ServletUtils.getIpAddr());
  }

  private void setRequest(String forwarded, String remote) {
    HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
        HttpServletRequest.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class},
        (proxy, method, args) -> {
          if ("getHeader".equals(method.getName())) {
            return "x-forwarded-for".equalsIgnoreCase((String) args[0]) ? forwarded : null;
          }
          return "getRemoteAddr".equals(method.getName()) ? remote : null;
        });
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
  }
}
