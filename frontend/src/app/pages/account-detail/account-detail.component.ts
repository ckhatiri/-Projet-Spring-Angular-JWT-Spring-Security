import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { AccountService } from '../../services/account.service';
import { AccountOperation, BankAccount } from '../../models/account.model';

@Component({
  selector: 'app-account-detail',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './account-detail.component.html'
})
export class AccountDetailComponent implements OnInit {
  accountId = '';
  account: BankAccount | null = null;
  operations: AccountOperation[] = [];
  errorMessage = '';
  successMessage = '';

  operationForm = { amount: 0, description: '' };
  transferForm = { toAccountId: '', amount: 0, description: '' };

  constructor(private route: ActivatedRoute, private accountService: AccountService) {}

  ngOnInit(): void {
    this.accountId = this.route.snapshot.paramMap.get('accountId') ?? '';
    this.load();
  }

  load(): void {
    this.accountService.getAccount(this.accountId).subscribe(account => this.account = account);
    this.accountService.getHistory(this.accountId).subscribe(operations => this.operations = operations);
  }

  doDebit(): void {
    this.runOperation(this.accountService.debit({ accountId: this.accountId, ...this.operationForm }));
  }

  doCredit(): void {
    this.runOperation(this.accountService.credit({ accountId: this.accountId, ...this.operationForm }));
  }

  doTransfer(): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.accountService.transfer({ fromAccountId: this.accountId, ...this.transferForm }).subscribe({
      next: () => {
        this.successMessage = 'Virement effectué avec succès';
        this.transferForm = { toAccountId: '', amount: 0, description: '' };
        this.load();
      },
      error: (err) => this.errorMessage = err.error?.message ?? 'Erreur lors du virement'
    });
  }

  private runOperation(obs: Observable<AccountOperation>): void {
    this.errorMessage = '';
    this.successMessage = '';
    obs.subscribe({
      next: () => {
        this.successMessage = 'Opération effectuée avec succès';
        this.operationForm = { amount: 0, description: '' };
        this.load();
      },
      error: (err) => this.errorMessage = err.error?.message ?? 'Erreur lors de l\'opération'
    });
  }
}
