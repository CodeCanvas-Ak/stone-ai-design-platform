import request from "./index";
import type { ApiResponse } from "./index";
import { UserRole } from "@/types/role";

export interface LoginDTO {
  account: string;
  password: string;
}


export interface RegisterDTO {
  account: string;
  password: string;
  email?: string;
  phone?: string;
  locale?: string;
  role?: number;
  inviteCode?: string;
  emailCode?: string;
  branchName?: string;
  branchRegion?: string;
  branchRegulation?: string;
}


export interface LoginVO {
  userId: string;
  account: string;
  role: number;
  avatarUrl?: string;
  token: string;
  email?: string;
  phone?: string;
}

export async function loginApi(data: LoginDTO): Promise<LoginVO> {
  const response = await request.post<ApiResponse<LoginVO>>('/auth/login', data);
  if (response.data.code !== 0) {
    throw new Error(response.data.message || '登录失败');
  }
  return response.data.data;
}

export async function registerApi(data: RegisterDTO): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/auth/register', data);
  return response.data;
}

export async function sendRegisterCodeApi(email: string): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/auth/register/code', { email });
  return response.data;
}

export async function verifyRegisterCodeApi(email: string, code: string): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/auth/register/code/verify', { email, code });
  return response.data;
}

export interface UpdateProfileDTO {
  email?: string;
  phone?: string;
  avatarUrl?: string;
}

export interface ChangePasswordDTO {
  oldPassword: string;
  newPassword: string;
}

export async function updateProfileApi(data: UpdateProfileDTO): Promise<ApiResponse<null>> {
  const response = await request.put<ApiResponse<null>>('/user/profile', data);
  return response.data;
}

export async function changePasswordApi(data: ChangePasswordDTO): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/user/change-password', data);
  return response.data;
}

export interface ForgotPasswordDTO {
  email: string;
}

export interface ResetPasswordDTO {
  email: string;
  code: string;
  newPassword: string;
  confirmPassword: string;
}

export async function sendForgotPasswordCodeApi(email: string): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/user/password/forgot', { email });
  return response.data;
}

export interface UserVO {
  id: string;
  account: string;
  role: number;
  avatarUrl?: string;
  email?: string;
  phone?: string;
}

export async function getProfileApi(): Promise<UserVO> {
  const response = await request.get<ApiResponse<UserVO>>('/user/profile');
  return response.data.data;
}

export async function getSalespersonsApi(): Promise<UserVO[]> {
  const response = await request.get<ApiResponse<UserVO[]>>('/user/salespersons');
  return response.data.data;
}

export async function resetPasswordApi(data: ResetPasswordDTO): Promise<ApiResponse<null>> {
  const response = await request.post<ApiResponse<null>>('/user/password/reset', data);
  return response.data;
}
