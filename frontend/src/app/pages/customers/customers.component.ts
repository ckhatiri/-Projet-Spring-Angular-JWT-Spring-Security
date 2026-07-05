import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/customer.model';

const EMPTY_CUSTOMER: Customer = { id: null, firstName: '', lastName: '', email: '' };

@Component({
  selector: 'app-customers',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  keyword = '';
  editingCustomer: Customer = { ...EMPTY_CUSTOMER };
  showForm = false;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.customerService.getCustomers(this.keyword).subscribe(customers => this.customers = customers);
  }

  onSearch(): void {
    this.loadCustomers();
  }

  openNewForm(): void {
    this.editingCustomer = { ...EMPTY_CUSTOMER };
    this.showForm = true;
    this.errorMessage = '';
  }

  openEditForm(customer: Customer): void {
    this.editingCustomer = { ...customer };
    this.showForm = true;
    this.errorMessage = '';
  }

  cancelForm(): void {
    this.showForm = false;
  }

  saveCustomer(): void {
    this.errorMessage = '';
    const request$ = this.editingCustomer.id
      ? this.customerService.updateCustomer(this.editingCustomer.id, this.editingCustomer)
      : this.customerService.createCustomer(this.editingCustomer);

    request$.subscribe({
      next: () => {
        this.showForm = false;
        this.loadCustomers();
      },
      error: (err) => this.errorMessage = err.error?.message ?? 'Erreur lors de l\'enregistrement'
    });
  }

  deleteCustomer(customer: Customer): void {
    if (!customer.id || !confirm(`Supprimer le client "${customer.firstName} ${customer.lastName}" ?`)) {
      return;
    }
    this.customerService.deleteCustomer(customer.id).subscribe(() => this.loadCustomers());
  }
}
