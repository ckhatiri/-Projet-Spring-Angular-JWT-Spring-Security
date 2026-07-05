export interface BankAccount {
  accountId: string;
  balance: number;
  createdAt: string;
  type: 'CA' | 'SA';
  overDraft: number | null;
  interestRate: number | null;
  customerId: number;
}

export interface AccountOperation {
  id: number;
  operationDate: string;
  amount: number;
  type: 'DEBIT' | 'CREDIT';
  description: string;
  performedBy: string;
}
