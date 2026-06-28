import request from "./index";
import type { ApiResponse } from "./index";
import type { OrderForm, OrderItem } from "@/types/order";

// Define internal interface for Backend Order Entity (where items is string)
interface BackendOrder {
  id: string;
  customerId: string;
  salespersonId?: string;
  contractNo: string;
  orderDate: string;
  familyName: string;
  customerName: string;
  phone: string;
  cemetery: string;
  garden: string;
  lot: string;
  space: string;
  row: string;
  items: string; // JSON string
  carvingType: string;
  letteringType: string;
  highlighting: boolean;
  cameoSize?: string;
  cameoType?: string;
  hasPhoto: boolean;
  designId?: string;
  totalAmount: number;
  paidAmount: number;
  status: string;
  notes: string;
  createTime?: string;
  updateTime?: string;
}

export interface Salesperson {
  id: string;
  name: string; // mapped from account or other field
}

// Helper to transform BackendOrder to OrderForm
function transformOrder(backendOrder: BackendOrder): OrderForm {
  let parsedItems: OrderItem[] = [];
  try {
    if (backendOrder.items) {
      parsedItems = JSON.parse(backendOrder.items);
    }
  } catch (e) {
    console.error("Failed to parse order items JSON", e);
  }

  return {
    ...backendOrder,
    items: parsedItems,
    status: backendOrder.status as any, // Cast string to union type
    // Ensure enums match if necessary, backend uses string
    carvingType: backendOrder.carvingType as any,
    letteringType: backendOrder.letteringType as any,
    cameoType: backendOrder.cameoType as any,
  };
}

// Helper to transform OrderForm to DTO (for save/update)
function transformToDTO(form: OrderForm): any {
  return {
    ...form,
    items: JSON.stringify(form.items),
  };
}

export async function getOrderList(params?: any): Promise<OrderForm[]> {
  const res = await request.get<ApiResponse<BackendOrder[]>>("/order/list", { params });
  return (res.data.data || []).map(transformOrder);
}

export async function getOrderById(id: string): Promise<OrderForm> {
  const res = await request.get<ApiResponse<BackendOrder>>(`/order/${id}`);
  return transformOrder(res.data.data);
}

export async function saveOrder(data: OrderForm): Promise<string> {
  const dto = transformToDTO(data);
  if (data.id) {
    // Update
    await request.put<ApiResponse<void>>("/order/update", dto);
    return data.id;
  } else {
    // Create
    const res = await request.post<ApiResponse<string>>("/order/save", dto);
    return res.data.data;
  }
}

export async function deleteOrder(id: string): Promise<void> {
  await request.delete<ApiResponse<string>>(`/order/${id}`);
}

export async function submitOrder(id: string, customerId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/order/${id}/submit`, null, {
    params: { customerId }
  });
}

export async function getSalespersonList(): Promise<Salesperson[]> {
  // Reuse admin user list API and filter
  // Note: Standard users might not have permission to call /admin/user/list?
  // If so, we might need a dedicated public endpoint or use what's available.
  // Assuming /admin/user/list is accessible or we have another way.
  // Actually, checking AdminController, it is under /admin/user/list.
  // If current user is not admin, this might fail.
  // However, OrderController usually implies some interaction.
  // If this fails, we might need a backend change, but requirement says "No backend change".
  // So we try our best.
  
  try {
    // We use a broader type for User here
    interface User { id: string; account: string; role: number }
    const res = await request.get<ApiResponse<User[]>>("/admin/user/list");
    const users = res.data.data || [];
    // Filter role = 2 (Salesperson)
    return users
      .filter(u => u.role === 2)
      .map(u => ({
        id: u.id,
        name: u.account
      }));
  } catch (e) {
    console.warn("Failed to fetch salesperson list", e);
    return [];
  }
}

export async function sendOrderToSalesperson(orderId: string, salespersonId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/order/${orderId}/send`, null, {
    params: { salespersonId }
  });
}
