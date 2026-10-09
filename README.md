说明:
Java版本: 21（构建及使用本组件的服务均需 Java 21 或以上）
构建工具: Maven 3.6.3 或以上
依赖基线: Spring Boot 3.5.16 / Spring Framework 6，JSON 使用 Jackson 2（版本由 Spring Boot 管理）。
调用方需使用兼容的 Spring Boot 3.x / Spring Framework 6；旧版 Spring Boot 2.x 服务需先升级。

构建并安装到本机 Maven 仓库:

```shell
mvn clean install
```

其他服务引用本组件:

```xml
<dependency>
    <groupId>com.payment.google</groupId>
    <artifactId>google-api-server</artifactId>
    <version>1.0.0</version>
</dependency>
```

仅打包可执行 `mvn clean package`，生成 `target/google-api-server-1.0.0.jar`。
本组件作为依赖库发布，生成普通 JAR。
如需发布到私服，请配置目标仓库及 Maven 凭证后使用 `mvn deploy`。

要使用本组件，首先必须要配置好yml文件。
没有配置的话，虽然可以运行，但是在调用api的时候会抛出没有配置数据的异常

配置文件yml格式:

```yaml
google:
  http:
    connect-timeout: 10s
    read-timeout: 30s
  identity:
    clients:
      - client: "client1"
      - client: "client2"
  oauth:
    keys:
      - packageName: "packageName1"
        privateKey: "privateKey1"
        clientEmail: "clientEmail1"
      - packageName: "packageName2"
        privateKey: "privateKey2"
        clientEmail: "clientEmail2"
```

HTTP 配置使用 `google.http` 前缀，默认连接和读取超时均为 60 秒。
模块注册 `googleRestTemplate` 和 `googleClientHttpRequestFactory`，可通过同名 Bean 自定义覆盖。
如果调用方提供 `GoogleStoreApiService` Bean，模块不会再创建默认实现。
JSON 解析独立于宿主应用配置，支持字符串毫秒时间及 RFC 3339 时间，并忽略 Google 新增的未知字段。

```
api接口说明:

GoogleIdentity verifyAndParseIdentityToken(String identityToken);
说明:校验谷歌登录的token
参数:谷歌登录时客户端获取到的identityToken
成功:谷歌用户登录信息对象

String googleAccessToken(String packageName);
参数:包名
成功:调用谷歌商城api的accessToken

GoogleSubscription subscriptionDetails(String token, String packageName);
说明:校验token,包名
参数:谷歌订阅时谷歌商城返回的交易token,订阅客户端的包名
成功:谷歌订阅对象

GooglePurchase oneTimePurchaseDetails(String token, String productId, String packageName);
说明:校验token,产品id,包名
参数:谷歌一次性购买时谷歌商城返回的交易token,一次性购买的产品id,订阅客户端的包名
成功:谷歌一次性购买对象

GooglePurchaseV2 oneTimePurchaseDetailsV2(String token, String packageName);
说明:校验token,包名
参数:谷歌一次性购买时谷歌商城返回的交易token,订阅客户端的包名
成功:谷歌一次性购买对象


```

- 错误码:

| 错误码    | 错误信息                                | 
|:-------|:------------------------------------| 
| 500100 | 未配置googleIdentityProperties里面的参数    |
| 500101 | 未配置googleOAuthProperties里面的参数       |
| 500102 | yml中packageName为空                   |
| 500103 | 网络请求谷歌accessToken失败                 |
| 500200 | 传入的谷歌identityToken为空                |
| 500201 | 谷歌identityToken校验失败                 |
| 500202 | 谷歌identityToken过期或yml配置的clientId不匹配 |
| 500301 | 传入的token为空                          |
| 500302 | 传入的packageName为空                    |
| 500303 | 传入的productId为空                      |
| 404002 | 苹果获取订单信息失败                          |
| 500501 | 未知错误                                |


