import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ChartConfiguration, ChartData } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { AccountService } from '../../services/account.service';
import { CustomerService } from '../../services/customer.service';
import { BankAccount } from '../../models/account.model';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  totalCustomers = 0;
  totalAccounts = 0;
  totalBalance = 0;

  accountTypeChartData: ChartData<'doughnut'> = { labels: [], datasets: [{ data: [] }] };
  accountTypeChartOptions: ChartConfiguration['options'] = { responsive: true };

  balancesChartData: ChartData<'bar'> = { labels: [], datasets: [{ data: [], label: 'Solde (MAD)' }] };
  balancesChartOptions: ChartConfiguration['options'] = { responsive: true };

  constructor(private accountService: AccountService, private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getCustomers().subscribe(customers => this.totalCustomers = customers.length);

    this.accountService.getAllAccounts().subscribe(accounts => {
      this.totalAccounts = accounts.length;
      this.totalBalance = accounts.reduce((sum, a) => sum + a.balance, 0);
      this.buildCharts(accounts);
    });
  }

  private buildCharts(accounts: BankAccount[]): void {
    const currentCount = accounts.filter(a => a.type === 'CA').length;
    const savingCount = accounts.filter(a => a.type === 'SA').length;

    this.accountTypeChartData = {
      labels: ['Comptes courants', 'Comptes épargne'],
      datasets: [{ data: [currentCount, savingCount], backgroundColor: ['#0d6efd', '#198754'] }]
    };

    this.balancesChartData = {
      labels: accounts.map(a => a.accountId),
      datasets: [{
        data: accounts.map(a => a.balance),
        label: 'Solde (MAD)',
        backgroundColor: accounts.map(a => a.type === 'CA' ? '#0d6efd' : '#198754')
      }]
    };
  }
}
