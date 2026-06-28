// src/types/order.ts

export type OrderStatus = 'draft' | 'pending' | 'processing' | 'production' | 'completed' | 'cancelled';

export interface OrderItem {
  type: 'tablet' | 'base' | 'bench' | 'vase' | 'other';
  description: string;
  color: string;
  size?: string;
  price?: number;
}

export interface OrderForm {
  id?: string;
  customerId?: string;     // 客户ID
  salespersonId?: string;  // 销售员ID
  customerAccount?: string; // Add this
  salespersonAccount?: string; // Add this
  contractNo: string;      // 合同号
  orderDate: string;       // 订单日期
  familyName: string;      // 家族姓氏 (Family Name)
  customerName: string;    // 客户姓名
  phone: string;           // 联系电话

  // 位置信息 (Location)
  cemetery: string;        // 陵园
  garden: string;          // 园区 (Garden)
  lot: string;            // 区域 (Lot)
  space: string;          // 墓位 (Space)
  row: string;            // 排号 (Row)

  // 产品配置
  items: OrderItem[];     // 包含 Tablet, Base, Vase, Bench 等

  // 工艺与刻字 (Carving & Lettering)
  carvingType: 'flat' | 'shaped' | 'other'; // 雕刻类型
  letteringType: 'u-sunk' | 'v-sunk' | 'other'; // 刻字工艺
  highlighting: boolean; // 是否描金/黑

  // 瓷像 (Cameo)
  cameoSize?: string;
  cameoType?: 'ceramic' | 'stainless';
  hasPhoto: boolean;

  // 关联的设计ID (从 DesignPage 保存的设计)
  designId?: string;

  // 财务
  totalAmount: number;
  paidAmount: number;
  status: OrderStatus;
  notes: string;          // Special Instructions
}
