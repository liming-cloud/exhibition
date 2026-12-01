import { AppRouteRecord } from '@/types/router'

/**
 * 后台菜单与页面（前端路由模式）
 * 编辑页不在菜单里显示（isHide），activePath 让菜单高亮回到对应列表
 */
export const routeModules: AppRouteRecord[] = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: '/dashboard',
    meta: { title: '概览', icon: 'ri:home-smile-2-line', fixedTab: true }
  },
  {
    path: '/exhibition',
    name: 'ExhibitionGroup',
    component: '/index/index',
    meta: { title: '展会管理', icon: 'ri:calendar-event-line' },
    children: [
      {
        path: 'list',
        name: 'Exhibition',
        component: '/exhibition',
        meta: { title: '展会列表', icon: 'ri:list-check', keepAlive: true }
      },
      {
        path: 'edit/:id?',
        name: 'ExhibitionEdit',
        component: '/exhibition/edit',
        meta: { title: '编辑展会', isHide: true, activePath: '/exhibition/list' }
      },
      {
        path: 'registration',
        name: 'Registration',
        component: '/registration',
        meta: { title: '报名管理', icon: 'ri:user-follow-line', keepAlive: true }
      }
    ]
  },
  {
    path: '/content',
    name: 'Content',
    component: '/index/index',
    meta: { title: '内容管理', icon: 'ri:article-line' },
    children: [
      {
        path: 'news',
        name: 'News',
        component: '/news',
        meta: { title: '市场资讯', icon: 'ri:newspaper-line', keepAlive: true }
      },
      {
        path: 'news/edit/:id?',
        name: 'NewsEdit',
        component: '/news/edit',
        meta: { title: '编辑资讯', isHide: true, activePath: '/content/news' }
      },
      {
        path: 'policy',
        name: 'Policy',
        component: '/policy',
        meta: { title: '补贴政策', icon: 'ri:money-cny-circle-line', keepAlive: true }
      },
      {
        path: 'policy/edit/:id?',
        name: 'PolicyEdit',
        component: '/policy/edit',
        meta: { title: '编辑补贴', isHide: true, activePath: '/content/policy' }
      },
      {
        path: 'cases',
        name: 'Cases',
        component: '/cases',
        meta: { title: '案例', icon: 'ri:award-line', keepAlive: true }
      },
      {
        path: 'cases/edit/:id?',
        name: 'CasesEdit',
        component: '/cases/edit',
        meta: { title: '编辑案例', isHide: true, activePath: '/content/cases' }
      },
      {
        path: 'carousel',
        name: 'Carousel',
        component: '/carousel',
        meta: { title: '首页轮播图', icon: 'ri:image-line', keepAlive: true }
      },
      {
        path: 'download',
        name: 'Download',
        component: '/download',
        meta: { title: '资料下载', icon: 'ri:file-download-line', keepAlive: true }
      }
    ]
  },
  {
    path: '/site',
    name: 'Site',
    component: '/index/index',
    meta: { title: '联系与顾问', icon: 'ri:contacts-book-line' },
    children: [
      {
        path: 'contact',
        name: 'Contact',
        component: '/contact',
        meta: { title: '联系信息', icon: 'ri:phone-line' }
      },
      {
        path: 'consultant',
        name: 'Consultant',
        component: '/consultant',
        meta: { title: '顾问', icon: 'ri:customer-service-2-line', keepAlive: true }
      }
    ]
  }
]
