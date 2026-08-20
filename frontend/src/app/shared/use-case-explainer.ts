import { Component, computed, inject, input } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, of } from 'rxjs';
import { ApiService } from '../api/api.service';
import { UseCase } from '../api/models';

/** Renders the backend explanation and Spring AI snippet that belongs to a demo page. */
@Component({
  selector: 'app-use-case-explainer',
  template: `
    @let current = useCase();
    @if (current) {
      <section class="explainer">
        <h2>{{ current.title }}</h2>
        <p>{{ current.description }}</p>
        <code class="endpoint">{{ current.endpoint }}</code>
        <pre>{{ current.snippet }}</pre>
      </section>
    }
  `,
  styles: `
    .explainer {
      background: #0f172a;
      border: 1px solid #1e293b;
      border-radius: 12px;
      color: #e2e8f0;
      padding: 1rem 1.25rem;
    }
    h2 {
      margin: 0 0 0.5rem;
      font-size: 1.15rem;
    }
    p {
      margin: 0 0 0.75rem;
      line-height: 1.5;
    }
    .endpoint {
      background: #1e293b;
      border-radius: 6px;
      display: inline-block;
      font-size: 0.85rem;
      padding: 0.15rem 0.5rem;
    }
    pre {
      background: #020617;
      border-radius: 8px;
      margin: 0.75rem 0 0;
      overflow-x: auto;
      padding: 0.75rem;
    }
  `,
})
export class UseCaseExplainer {
  readonly useCaseId = input.required<string>();

  private readonly api = inject(ApiService);
  private readonly catalog = toSignal(
    this.api.useCases().pipe(catchError(() => of<UseCase[]>([]))),
    {
      initialValue: [] as UseCase[],
    },
  );

  protected readonly useCase = computed(() =>
    this.catalog().find((entry) => entry.id === this.useCaseId()),
  );
}
