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

// 展会详情页统一显示的「参展服务」（#55）：文案只在这里维护，后台展会正文里不再写公司介绍和联系方式
export const exhibitionServices = [
  { icon: 'fa-compass', title: '参展方案', desc: '十余年外展操作经验，按企业情况给出参展方案和订展策略' },
  {
    icon: 'fa-plane-departure',
    title: '一站式服务',
    desc: '展位、搭建、展品物流、签证、机票酒店、海外行程全程操办'
  },
  { icon: 'fa-hand-holding-usd', title: '补贴申请', desc: '展后协助申请「中小企业国际市场开拓资金」补贴' },
  { icon: 'fa-bullhorn', title: '市场信息', desc: '真实传递展会信息与现场实况，提供更多市场咨询' }
]
