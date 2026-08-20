import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { HistoryMessage } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-memory-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="memory" />

    <form class="panel" (ngSubmit)="send()">
      <label>
        Conversation id
        <input name="conversationId" [(ngModel)]="conversationId" required />
      </label>
      <label>
        Message
        <textarea name="message" rows="2" [(ngModel)]="message" required></textarea>
      </label>
      <div class="actions">
        <button type="submit" [disabled]="loading()">
          {{ loading() ? 'Sending...' : 'Send' }}
        </button>
        <button type="button" (click)="loadHistory()">Reload history</button>
        <button type="button" (click)="clear()">Clear conversation</button>
      </div>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    <section class="panel">
      <h3>Conversation window kept by ChatMemory</h3>
      @for (entry of history(); track $index) {
        <p class="turn">
          <strong>{{ entry.role }}:</strong> {{ entry.text }}
        </p>
      } @empty {
        <p class="meta">No messages stored for this conversation id yet.</p>
      }
    </section>
  `,
  styles: `
    .actions {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }
    .turn {
      white-space: pre-wrap;
    }
    .meta {
      color: #94a3b8;
    }
  `,
})
export class MemoryPage {
  private readonly api = inject(ApiService);

  protected conversationId = 'demo-1';
  protected message = 'My favourite framework is Spring. Remember that.';
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly history = signal<HistoryMessage[]>([]);

  protected send(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.memoryChat(this.conversationId, this.message).subscribe({
      next: () => {
        this.loading.set(false);
        this.loadHistory();
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }

  protected loadHistory(): void {
    this.api.memoryHistory(this.conversationId).subscribe({
      next: (history) => this.history.set(history),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }

  protected clear(): void {
    this.api.clearMemory(this.conversationId).subscribe({
      next: () => this.history.set([]),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }
}
