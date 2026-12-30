// shared API types
export type Role = 'ADMIN' | 'STAFF'
export type PurchaseOrderStatus = 'PENDING' | 'RECEIVED'
export type SalesOrderStatus = 'PENDING' | 'COMPLETED'
export type MovementType =
  | 'PURCHASE'
  | 'SALE'
  | 'TRANSFER_OUT'
  | 'TRANSFER_IN'
  | 'ADJUSTMENT_IN'
  | 'ADJUSTMENT_OUT'

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export interface AuthUser {
  id: number
  fullName: string
  email: string
  role: Role
}

export interface User {
  id: number
  fullName: string
  email: string
  role: Role
  active: boolean
}

export interface Category {
  id: number
  name: string
  description: string | null
}

export interface Product {
  id: number
  name: string
  sku: string
  description: string | null
  unit: string
  reorderLevel: number
  category: Category
}

export interface Supplier {
  id: number
  name: string
  contactPerson: string | null
  email: string | null
  phone: string | null
  address: string | null
}

export interface Warehouse {
  id: number
  name: string
  location: string
  address: string | null
  contactPerson: string | null
  phone: string | null
}

export interface ProductBatch {
  id: number
  batchNumber: string
  manufacturingDate: string | null
  expiryDate: string | null
  purchasePrice: number
  product: Product
}

export interface WarehouseStock {
  id: number
  warehouse: Warehouse
  batch: ProductBatch
  quantity: number
}

export interface PurchaseOrder {
  id: number
  orderDate: string
  status: PurchaseOrderStatus
  supplier: Supplier
  warehouse: Warehouse
}

export interface PurchaseOrderItem {
  id: number
  purchaseOrder: PurchaseOrder
  product: Product
  quantity: number
  unitPrice: number
}

export interface SalesOrder {
  id: number
  customerName: string
  orderDate: string
  status: SalesOrderStatus
  warehouse: Warehouse
}

export interface SalesOrderItem {
  id: number
  salesOrder: SalesOrder
  product: Product
  quantity: number
  sellingPrice: number
}

export interface StockMovement {
  id: number
  product: Product
  warehouse: Warehouse
  batch: ProductBatch | null
  movementType: MovementType
  quantity: number
  reason: string | null
  movementDate: string
  createdBy: AuthUser | null
}

export interface LowStockAlert {
  product: Product
  totalStock: number
}

export interface NearExpiryAlert {
  stockId: number
  batchNumber: string
  expiryDate: string
  quantity: number
  productId: number
  productName: string
  productSku: string
  warehouseId: number
  warehouseName: string
  daysUntilExpiry: number
}

export interface WarehouseStockSummary {
  warehouseId: number
  warehouseName: string
  totalQuantity: number
  totalValue: number
}

export interface OrderSummary {
  totalOrders: number
  pendingOrders: number
  completedOrders: number
  totalValue: number
}

export interface WarehouseQuantitySummary {
  warehouseId: number
  warehouseName: string
  totalQuantity: number
}

export interface StaffDashboardData {
  availableStock: number
  expiredStock: number
  pendingPurchaseOrders: number
  pendingSalesOrders: number
  warehouseStock: WarehouseQuantitySummary[]
  lowStockProducts: LowStockAlert[]
  nearExpiryBatches: NearExpiryAlert[]
  recentMovements: StockMovement[]
}

export interface DashboardData {
  totalProducts: number
  availableStock: number
  expiredStock: number
  totalSuppliers: number
  totalWarehouses: number
  inventoryValue: number
  warehouseStock: WarehouseStockSummary[]
  purchaseSummary: OrderSummary
  salesSummary: OrderSummary
  lowStockProducts: LowStockAlert[]
  nearExpiryBatches: NearExpiryAlert[]
  recentMovements: StockMovement[]
}
