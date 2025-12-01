package org.co.service;

import org.co.framework.constants.Constants;
import org.springframework.stereotype.Service;

/**
 * Hello 服务
 */
@Service
public class HelloService {

    public String getHelloMessage() {
        return Constants.HELLO_MESSAGE;
    }
}


