import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { ToolAnswer } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-tools-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="tool-calling" />

    <form class="panel" (ngSubmit)="ask()">
      <label>
        Question about an order
        <textarea name="question" rows="2" [(ngModel)]="question" required></textarea>
      </label>
      <button type="submit" [disabled]="loading()">
        {{ loading() ? 'Calling tools...' : 'Ask' }}
      </button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @let result = answer();
    @if (result) {
      <section class="panel">
        <p class="answer">{{ result.answer }}</p>
        <p class="meta">Order ids the tool can resolve: {{ result.knownOrderIds.join(', ') }}</p>
      </section>
    }
  `,
  styles: `
    .answer {
      white-space: pre-wrap;
    }
    .meta {
      color: #94a3b8;
      font-size: 0.85rem;
    }
  `,
})
export class ToolsPage {
  private readonly api = inject(ApiService);

  protected question = 'What is the delivery date of order A-1001?';
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly answer = signal<ToolAnswer | null>(null);

  protected ask(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.askWithTools(this.question).subscribe({
      next: (answer) => {
        this.answer.set(answer);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }
}
