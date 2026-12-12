package com.team3.hrbank.global.util;

import jakarta.servlet.http.HttpServletRequest;

// 클라이언트의 Ip 주소를 꺼내기
public class ClientIpUtils {

    // private으로 막은 기본 생성자(객체 생성 방지, static)
    private ClientIpUtils() {}

    public static String getClientIp(HttpServletRequest request) {
        return request.getRemoteAddr(); // IP를 문자열로 얻기
    }
}
