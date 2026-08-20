import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { TestCustomer, TestDataPlan } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-structured-output-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="structured-output" />

    <form class="panel" (ngSubmit)="generateCustomers()">
      <h3>Generate test data as typed records</h3>
      <label class="inline">
        Count
        <input name="count" type="number" min="1" max="20" [(ngModel)]="count" />
      </label>
      <label>
        Country
        <input name="country" [(ngModel)]="country" required />
      </label>
      <button type="submit" [disabled]="loading()">Generate customers</button>
    </form>

    <form class="panel" (ngSubmit)="generatePlan()">
      <h3>Generate a test data plan</h3>
      <label>
        Domain
        <input name="domain" [(ngModel)]="domain" required />
      </label>
      <button type="submit" [disabled]="loading()">Generate plan</button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }

    @if (customers().length > 0) {
      <section class="panel">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Email</th>
              <th>Country</th>
              <th>Age</th>
              <th>Active</th>
            </tr>
          </thead>
          <tbody>
            @for (customer of customers(); track customer.email) {
              <tr>
                <td>{{ customer.name }}</td>
                <td>{{ customer.email }}</td>
                <td>{{ customer.country }}</td>
                <td>{{ customer.age }}</td>
                <td>{{ customer.active ? 'yes' : 'no' }}</td>
              </tr>
            }
          </tbody>
        </table>
      </section>
    }

    @let currentPlan = plan();
    @if (currentPlan) {
      <section class="panel">
        <h3>{{ currentPlan.domain }}</h3>
        <p><strong>Entities:</strong> {{ currentPlan.entities.join(', ') }}</p>
        <p><strong>Edge cases:</strong> {{ currentPlan.edgeCases.join(', ') }}</p>
        <p>{{ currentPlan.notes }}</p>
      </section>
    }
  `,
  styles: `
    table {
      border-collapse: collapse;
      width: 100%;
    }
    th,
    td {
      border-bottom: 1px solid #1e293b;
      padding: 0.35rem 0.5rem;
      text-align: left;
    }
  `,
})
export class StructuredOutputPage {
  private readonly api = inject(ApiService);

  protected count = 5;
  protected country = 'Germany';
  protected domain = 'e-commerce orders';
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly customers = signal<TestCustomer[]>([]);
  protected readonly plan = signal<TestDataPlan | null>(null);

  protected generateCustomers(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.structuredCustomers(this.count, this.country).subscribe({
      next: (customers) => {
        this.customers.set(customers);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }

  protected generatePlan(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.structuredPlan(this.domain).subscribe({
      next: (plan) => {
        this.plan.set(plan);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }
}
