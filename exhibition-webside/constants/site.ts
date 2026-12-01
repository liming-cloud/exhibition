// 站点固定素材：Logo（TOPEXPO，R1）与微信二维码（R7），换素材时替换 public/ 下的文件
export const site = {
  name: '雅博展览',
  company: '雅博国际展览（天津）有限公司',
  logo: '/logo.png',
  // 默认微信二维码：后台「联系信息」上传了二维码时用后台的，这里只作回退
  qrcode: '/qrcode.png',
  // 错误页兜底电话：错误页不依赖接口，后台改了电话时这里也要改
  hotline: '010-53630591/2/3'
}
