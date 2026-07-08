 export interface BankCardItem {
   id: number
   bankName: string
   cardName: string
   cardNumber: string
   cardType: string
   initialBalance: number
   currentBalance: number
   incomeTotal: number
   expenseTotal: number
   status: number
   remark?: string
   creatorId: number
   creatorName: string
   createdAt: string
 }
 
 export interface BankCardQueryParams {
   pageNum?: number
   pageSize?: number
   bankName?: string
   cardName?: string
   cardType?: string
   status?: number
 }
 
 export interface CardAssociatedRecord {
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
