export type Role = 'admin' | 'user' | 'guest';

export interface VerificationData {
    email: string;
    code: string;
}

export interface RoleSelectionData {
    selectedRole: Role;
}