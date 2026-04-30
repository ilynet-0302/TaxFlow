export enum UserRole { USER = 'USER', ADMIN = 'ADMIN' }
export enum UserType { INDIVIDUAL = 'INDIVIDUAL', FREELANCER = 'FREELANCER', SELF_EMPLOYED = 'SELF_EMPLOYED', PROPERTY_OWNER = 'PROPERTY_OWNER', VEHICLE_OWNER = 'VEHICLE_OWNER' }
export enum ObligationStatus { UPCOMING = 'UPCOMING', DUE_SOON = 'DUE_SOON', PAID = 'PAID', OVERDUE = 'OVERDUE', CANCELLED = 'CANCELLED' }
export enum ObligationType { INCOME_TAX = 'INCOME_TAX', SOCIAL_SECURITY = 'SOCIAL_SECURITY', HEALTH_INSURANCE = 'HEALTH_INSURANCE', PROPERTY_TAX = 'PROPERTY_TAX', VEHICLE_TAX = 'VEHICLE_TAX', VAT = 'VAT', CORPORATE_TAX = 'CORPORATE_TAX', OTHER = 'OTHER' }
export enum RecurrenceType { MONTHLY = 'MONTHLY', QUARTERLY = 'QUARTERLY', YEARLY = 'YEARLY', CUSTOM = 'CUSTOM' }

export interface AuthResponse {
  token: string;
  email: string;
  fullName: string;
  role: string;
  userId: number;
}

export interface UserProfile {
  id: number;
  userType: UserType | null;
  monthlyIncomeEstimate: number | null;
  yearlyIncomeEstimate: number | null;
  hasProperty: boolean;
  hasVehicle: boolean;
  selfEmployed: boolean;
  remindersEnabled: boolean;
  preferredReminderMethod: string;
}

export interface TaxRule {
  id: number;
  name: string;
  obligationType: ObligationType;
  userType: UserType | null;
  rate: number | null;
  fixedAmount: number | null;
  dueDay: number | null;
  dueMonth: number | null;
  recurrenceType: RecurrenceType | null;
  activeFrom: string | null;
  activeTo: string | null;
  sourceUrl: string | null;
  description: string | null;
  enabled: boolean;
}

export interface Obligation {
  id: number;
  taxRuleId: number | null;
  taxRuleName: string | null;
  obligationType: ObligationType;
  amount: number;
  dueDate: string;
  status: ObligationStatus;
  description: string | null;
  notes: string | null;
  createdAt: string | null;
}

export interface Payment {
  id: number;
  obligationId: number;
  paidAmount: number;
  paymentDate: string;
  note: string | null;
  proofFilePath: string | null;
  obligationDescription: string | null;
  obligationType: string | null;
  createdAt: string | null;
}

export interface DashboardData {
  totalUnpaid: number;
  totalPaidThisYear: number;
  nextDeadline: string | null;
  nextDeadlineDescription: string | null;
  overdueCount: number;
  dueThisMonthCount: number;
  pendingReminders: number;
}

export interface CalculationRequest {
  incomeAmount: number;
  userType: UserType;
  obligationType: ObligationType;
}

export interface BreakdownItem {
  label: string;
  amount: number;
  description: string;
}

export interface CalculationResult {
  grossIncome: number;
  recognizedExpenses: number;
  taxableIncome: number;
  estimatedTax: number;
  socialSecurity: number;
  healthInsurance: number;
  totalObligation: number;
  obligationType: string;
  userType: string;
  breakdown: BreakdownItem[];
}

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  readStatus: boolean;
  createdAt: string;
}
