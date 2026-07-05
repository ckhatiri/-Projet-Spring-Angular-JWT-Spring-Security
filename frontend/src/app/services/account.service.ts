import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AccountOperation, BankAccount } from '../models/account.model';

export interface CreateAccountRequest {
  customerId: string;
  initialBalance: number;
  overDraftOrInterestRate: number;
  accountType: 'CA' | 'SA';
}

export interface OperationRequest {
  accountId: string;
  amount: number;
  description: string;
}

export interface TransferRequest {
  fromAccountId: string;
  toAccountId: string;
  amount: number;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class AccountService {
  private apiUrl = 'http://localhost:8080/accounts';

  constructor(private http: HttpClient) {}

  getAllAccounts(): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(this.apiUrl);
  }

  getAccount(accountId: string): Observable<BankAccount> {
    return this.http.get<BankAccount>(`${this.apiUrl}/${accountId}`);
  }

  getAccountsByCustomer(customerId: number): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(`${this.apiUrl}/customer/${customerId}`);
  }

  createAccount(request: CreateAccountRequest): Observable<BankAccount> {
    return this.http.post<BankAccount>(this.apiUrl, request);
  }

  deleteAccount(accountId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${accountId}`);
  }

  debit(request: OperationRequest): Observable<AccountOperation> {
    return this.http.post<AccountOperation>(`${this.apiUrl}/debit`, request);
  }

  credit(request: OperationRequest): Observable<AccountOperation> {
    return this.http.post<AccountOperation>(`${this.apiUrl}/credit`, request);
  }

  transfer(request: TransferRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/transfer`, request);
  }

  getHistory(accountId: string): Observable<AccountOperation[]> {
    return this.http.get<AccountOperation[]>(`${this.apiUrl}/${accountId}/operations`);
  }
}
