package com.knowledge.solid.i_isp.bad;

/**
 * VÍ DỤ VI PHẠM ISP (Interface Segregation Principle):
 * "Fat interface" gộp quá nhiều khả năng không liên quan bắt mọi thiết bị đều phải implement.
 */
public interface BadMultiFunctionDevice {
    String print(String document);
    String scan(String document);
    String fax(String document);
}
