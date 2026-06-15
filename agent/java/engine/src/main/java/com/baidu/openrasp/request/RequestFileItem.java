package com.baidu.openrasp.request;

/**
 * 请求文件上传项数据类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>封装 multipart/form-data 请求中的文件上传信息</li>
 *   <li>存储表单项名称（name）和文件名（filename）</li>
 *   <li>用于文件上传安全检测</li>
 * </ul>
 *
 * @see AbstractRequest#fileParamCache
 */
public class RequestFileItem {

    private final String name;
    private final String filename;

    public RequestFileItem(String name, String fileName) {
        this.name = name;
        this.filename = fileName;
    }

    public String getName() {
        return name;
    }

    public String getFilename() {
        return filename;
    }

}
