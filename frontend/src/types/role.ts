export enum UserRole {
  CUSTOMER = 1,
  ADMIN = 2,
  SALESPERSON = 3,
  BRANCH_ADMIN = 4,
  SUPERADMIN = 5
}

export const ROLE_LABELS: Record<UserRole, string> = {
  [UserRole.CUSTOMER]: '普通用户',
  [UserRole.ADMIN]: '管理员',
  [UserRole.SALESPERSON]: '销售员',
  [UserRole.BRANCH_ADMIN]: '陵园管理员',
  [UserRole.SUPERADMIN]: '超级用户'
};
