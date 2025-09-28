说明:
Java版本: 1.8
Gradle版本: 5.6.3
要使用本组件，首先必须要配置好yml文件。
没有配置的话，虽然可以运行，但是在调用api的时候会抛出没有配置数据的异常

配置文件yml格式:

```yaml
google:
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


