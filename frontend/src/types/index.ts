export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T> {
  list: T[]
  pageNum: number
  pageSize: number
  total: number
}

export interface MenuItem {
  id: number
  menuName: string
  menuType: string
  parentId: number
  routePath?: string
  componentPath?: string
  icon?: string
  sortNo: number
  permissionCode?: string
  visible: number
  status: number
  children: MenuItem[]
}

export interface LoginUser {
  id: number
  username: string
  realName: string
  roleId: number
  roleCode: string
  roleName: string
  token?: string | null
  menus: MenuItem[]
}

export interface UserItem {
  id: number
  username: string
  realName: string
  mobile?: string
  roleId: number
  roleName: string
  status: number
  createdAt: string
}

export interface RoleItem {
  id: number
  roleName: string
  roleCode: string
  remark?: string
  status: number
}

export interface CategoryItem {
  id: number
  categoryName: string
  categoryType: string
  sortNo: number
  status: number
  remark?: string
}

export interface RecordItem {
  id: number
  recordType: string
  categoryId: number
  categoryName: string
  amount: number
  businessDate: string
  remark?: string
  creatorId: number
  creatorName: string
  createdAt: string
   bankCardId?: number
   bankName?: string
   cardName?: string
   cardNumber?: string
}

export interface RecordQueryParams {
  pageNum?: number
  pageSize?: number
  recordType?: string
  categoryId?: number
  keyword?: string
  startDate?: string
  endDate?: string
   bankCardId?: number
}

export interface StatisticsData {
  totalIncome: number
  totalExpense: number
  balance: number
}

export interface TrendPoint {
  label: string
  income: number
  expense: number
}

export interface CategoryRatioItem {
  categoryName: string
  amount: number
}

export interface DashboardData {
  overview: StatisticsData
  monthlyTrend: TrendPoint[]
  expenseCategoryRatio: CategoryRatioItem[]
  recentSevenDays: TrendPoint[]
}

export interface OperationLogItem {
  id: number
  moduleName: string
  operationType: string
  operatorId: number
  operatorName: string
  requestUri: string
  requestMethod: string
  requestParam?: string
  resultStatus: number
  operationTime: string
}
