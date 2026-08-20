import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { catchError, of } from 'rxjs';
import { ApiService } from './api/api.service';
import { Status } from './api/models';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly api = inject(ApiService);

  protected readonly navigation = [
    { path: '/', label: 'Overview' },
    { path: '/chat', label: 'Chat' },
    { path: '/streaming', label: 'Streaming' },
    { path: '/prompt-template', label: 'Prompt templates' },
    { path: '/memory', label: 'Memory' },
    { path: '/structured-output', label: 'Structured output' },
    { path: '/embeddings', label: 'Embeddings' },
    { path: '/tools', label: 'Tool calling' },
    { path: '/rag', label: 'RAG' },
    { path: '/image', label: 'Images' },
  ];

  protected readonly status = toSignal(
    this.api.status().pipe(catchError(() => of<Status | null>(null))),
    {
      initialValue: null as Status | null,
    },
  );
}
