import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { ApiService } from '../api/api.service';
import { UseCase } from '../api/models';

const ROUTE_BY_USE_CASE: Record<string, string> = {
  chat: '/chat',
  streaming: '/streaming',
  'prompt-template': '/prompt-template',
  memory: '/memory',
  'structured-output': '/structured-output',
  embeddings: '/embeddings',
  'tool-calling': '/tools',
  'rag-ingestion': '/rag',
  'rag-query': '/rag',
  'vector-search': '/rag',
  image: '/image',
};

@Component({
  selector: 'app-overview',
  imports: [RouterLink],
  template: `
    <h1>Spring AI use cases</h1>
    <p class="intro">
      Every card below is implemented by the Spring Boot backend of this project. The text and the
      snippets are served by <code>GET /api/use-cases</code>, so the UI always explains the code
      that is actually running.
    </p>

    <div class="grid">
      @for (useCase of useCases(); track useCase.id) {
        <article class="card">
          <h2>{{ useCase.title }}</h2>
          <p>{{ useCase.description }}</p>
          <code class="endpoint">{{ useCase.endpoint }}</code>
          <pre>{{ useCase.snippet }}</pre>
          <a [routerLink]="route(useCase.id)">Open the demo</a>
        </article>
      } @empty {
        <p>No use cases returned - is the backend running on port 8080?</p>
      }
    </div>
  `,
  styles: `
    .intro {
      max-width: 70ch;
      line-height: 1.6;
    }
    .grid {
      display: grid;
      gap: 1rem;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    }
    .card {
      background: #0f172a;
      border: 1px solid #1e293b;
      border-radius: 12px;
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
      padding: 1rem 1.25rem;
    }
    .card h2 {
      font-size: 1.05rem;
      margin: 0;
    }
    .card p {
      line-height: 1.5;
      margin: 0;
    }
    .endpoint {
      align-self: flex-start;
      background: #1e293b;
      border-radius: 6px;
      font-size: 0.8rem;
      padding: 0.15rem 0.5rem;
    }
    pre {
      background: #020617;
      border-radius: 8px;
      font-size: 0.8rem;
      margin: 0;
      overflow-x: auto;
      padding: 0.75rem;
    }
    a {
      color: #7dd3fc;
      margin-top: auto;
    }
  `,
})
export class Overview {
  private readonly api = inject(ApiService);

  protected readonly useCases = toSignal(
    this.api.useCases().pipe(catchError(() => of<UseCase[]>([]))),
    { initialValue: [] as UseCase[] },
  );

  protected route(useCaseId: string): string {
    return ROUTE_BY_USE_CASE[useCaseId] ?? '/';
  }
}
