import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { EmbeddingSummary, Match } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-embeddings-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="embeddings" />

    <form class="panel" (ngSubmit)="embed()">
      <h3>Embed a single text</h3>
      <label>
        Text
        <input name="text" [(ngModel)]="text" required />
      </label>
      <button type="submit">Embed</button>
    </form>

    @let currentSummary = summary();
    @if (currentSummary) {
      <section class="panel">
        <p>Dimensions: {{ currentSummary.dimensions }}</p>
        <pre>{{ currentSummary.preview.join(', ') }}</pre>
      </section>
    }

    <form class="panel" (ngSubmit)="compare()">
      <h3>Rank candidates by cosine similarity</h3>
      <label>
        Query
        <input name="query" [(ngModel)]="query" required />
      </label>
      <label>
        Candidates (one per line)
        <textarea name="candidates" rows="5" [(ngModel)]="candidates" required></textarea>
      </label>
      <button type="submit">Compare</button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @if (matches().length > 0) {
      <section class="panel">
        @for (match of matches(); track match.text) {
          <p>{{ match.score.toFixed(4) }} - {{ match.text }}</p>
        }
      </section>
    }
  `,
})
export class EmbeddingsPage {
  private readonly api = inject(ApiService);

  protected text = 'Spring AI abstracts model providers behind portable interfaces.';
  protected query = 'How do I retrieve similar documents?';
  protected candidates = [
    'A vector store finds the nearest embeddings for a query.',
    'Flyway runs database migrations at startup.',
    'Cosine similarity compares the direction of two vectors.',
  ].join('\n');

  protected readonly error = signal<string | null>(null);
  protected readonly summary = signal<EmbeddingSummary | null>(null);
  protected readonly matches = signal<Match[]>([]);

  protected embed(): void {
    this.error.set(null);
    this.api.embed(this.text).subscribe({
      next: (summary) => this.summary.set(summary),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }

  protected compare(): void {
    this.error.set(null);
    const lines = this.candidates
      .split('\n')
      .map((line) => line.trim())
      .filter((line) => line.length > 0);
    this.api.similarity(this.query, lines).subscribe({
      next: (matches) => this.matches.set(matches),
      error: (err: unknown) => this.error.set(errorText(err)),
    });
  }
}
