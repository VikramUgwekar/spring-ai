import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { RagAnswer, Source } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-rag-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="rag-ingestion" />

    <form class="panel" (ngSubmit)="ingest()">
      <h3>Ingest a document</h3>
      <label>
        Source name
        <input name="source" [(ngModel)]="source" />
      </label>
      <label>
        Format
        <select name="format" [(ngModel)]="format">
          <option value="text">text</option>
          <option value="markdown">markdown</option>
        </select>
      </label>
      <label>
        Content
        <textarea name="content" rows="6" [(ngModel)]="content" required></textarea>
      </label>
      <button type="submit">Ingest</button>
    </form>

    <section class="panel">
      <h3>Or upload a file (PDF, Word, text - parsed with Tika)</h3>
      <input type="file" (change)="upload($event)" />
    </section>

    @if (ingestedChunks() !== null) {
      <p class="meta">Stored {{ ingestedChunks() }} chunk(s) in the vector store.</p>
    }

    <app-use-case-explainer useCaseId="rag-query" />

    <form class="panel" (ngSubmit)="ask()">
      <label>
        Question
        <textarea name="question" rows="2" [(ngModel)]="question" required></textarea>
      </label>
      <div class="row">
        <label class="inline">
          topK
          <input name="topK" type="number" min="1" max="10" [(ngModel)]="topK" />
        </label>
        <label class="inline">
          Similarity threshold
          <input
            name="threshold"
            type="number"
            min="0"
            max="1"
            step="0.05"
            [(ngModel)]="similarityThreshold"
          />
        </label>
        <label class="inline">
          <input name="advanced" type="checkbox" [(ngModel)]="advanced" />
          Rewrite and expand the query
        </label>
      </div>
      <button type="submit" [disabled]="loading()">
        {{ loading() ? 'Retrieving...' : 'Ask' }}
      </button>
    </form>

    @let result = answer();
    @if (result) {
      <section class="panel">
        <p class="answer">{{ result.answer }}</p>
        <h4>Sources</h4>
        @for (item of result.sources; track $index) {
          <p class="source">
            <strong>{{ item.source }}</strong>
            @if (item.score !== null) {
              <span class="meta"> (score {{ item.score.toFixed(4) }})</span>
            }
            <br />
            {{ item.excerpt }}
          </p>
        }
      </section>
    }

    <app-use-case-explainer useCaseId="vector-search" />

    <form class="panel" (ngSubmit)="search()">
      <label>
        Vector search query
        <input name="searchQuery" [(ngModel)]="searchQuery" required />
      </label>
      <button type="submit">Search</button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @if (searchResults().length > 0) {
      <section class="panel">
        @for (item of searchResults(); track $index) {
          <p class="source">
            <strong>{{ item.source }}</strong
            ><br />{{ item.excerpt }}
          </p>
        }
      </section>
    }
  `,
  styles: `
    .row {
      display: flex;
      flex-wrap: wrap;
      gap: 1rem;
    }
    .answer,
    .source {
      white-space: pre-wrap;
    }
    .meta {
      color: #94a3b8;
      font-size: 0.85rem;
    }
  `,
})
export class RagPage {
  private readonly api = inject(ApiService);

  protected source = 'my-notes';
  protected format = 'text';
  protected content = 'Spring AI stores document chunks with their embeddings in a VectorStore.';
  protected question = 'How does the RAG pipeline of this project retrieve context?';
  protected topK = 4;
  protected similarityThreshold = 0.4;
  protected advanced = false;
  protected searchQuery = 'vector store';

  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly ingestedChunks = signal<number | null>(null);
  protected readonly answer = signal<RagAnswer | null>(null);
  protected readonly searchResults = signal<Source[]>([]);

  protected ingest(): void {
    this.error.set(null);
    this.api.ingest(this.content, this.source, this.format).subscribe({
      next: (result) => this.ingestedChunks.set(result.chunks),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }

  protected upload(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) {
      return;
    }
    this.error.set(null);
    this.api.uploadDocument(file).subscribe({
      next: (result) => this.ingestedChunks.set(result.chunks),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }

  protected ask(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.ragQuery(this.question, this.topK, this.similarityThreshold, this.advanced).subscribe({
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

  protected search(): void {
    this.error.set(null);
    this.api.vectorSearch(this.searchQuery, this.topK).subscribe({
      next: (results) => this.searchResults.set(results),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }
}
