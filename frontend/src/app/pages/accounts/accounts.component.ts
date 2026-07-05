import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountService, CreateAccountRequest } from '../../services/account.service';
import { CustomerService } from '../../services/customer.service';
import { BankAccount } from '../../models/account.model';
import { Customer } from '../../models/customer.model';

@Component({
  selector: 'app-accounts',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './accounts.component.html'
})
export class AccountsComponent implements OnInit {
  accounts: BankAccount[] = [];
  customers: Customer[] = [];
  customerIdFilter: number | null = null;
  showForm = false;
  errorMessage = '';

  newAccount: CreateAccountRequest = {
    customerId: '',
    initialBalance: 0,
    overDraftOrInterestRate: 0,
    accountType: 'CA'
  };

  constructor(
    private accountService: AccountService,
    private customerService: CustomerService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.customerService.getCustomers().subscribe(customers => this.customers = customers);

    this.route.queryParams.subscribe(params => {
      this.customerIdFilter = params['customerId'] ? Number(params['customerId']) : null;
      this.loadAccounts();
    });
  }

  loadAccounts(): void {
    const request$ = this.customerIdFilter
      ? this.accountService.getAccountsByCustomer(this.customerIdFilter)
      : this.accountService.getAllAccounts();

    request$.subscribe(accounts => this.accounts = accounts);
  }

  customerName(customerId: number): string {
    const customer = this.customers.find(c => c.id === customerId);
    return customer ? `${customer.firstName} ${customer.lastName}` : `#${customerId}`;
  }

  openNewForm(): void {
    this.newAccount = {
      customerId: this.customerIdFilter ? String(this.customerIdFilter) : '',
      initialBalance: 0,
      overDraftOrInterestRate: 0,
      accountType: 'CA'
    };
    this.showForm = true;
    this.errorMessage = '';
  }

  cancelForm(): void {
    this.showForm = false;
  }

  createAccount(): void {
    this.errorMessage = '';
    this.accountService.createAccount(this.newAccount).subscribe({
      next: () => {
        this.showForm = false;
        this.loadAccounts();
      },
      error: (err) => this.errorMessage = err.error?.message ?? 'Erreur lors de la création du compte'
    });
  }

  deleteAccount(account: BankAccount): void {
    if (!confirm(`Supprimer le compte ${account.accountId} ?`)) {
      return;
    }
    this.accountService.deleteAccount(account.accountId).subscribe(() => this.loadAccounts());
  }
}
