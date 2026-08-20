import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { ChatAnswer } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-prompt-template-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="prompt-template" />

    <form class="panel" (ngSubmit)="send()">
      <label>
        Topic
        <input name="topic" [(ngModel)]="topic" required />
      </label>
      <label>
        Audience
        <input name="audience" [(ngModel)]="audience" required />
      </label>
      <label>
        Language
        <input name="language" [(ngModel)]="language" required />
      </label>
      <label class="inline">
        Sentences
        <input name="sentences" type="number" min="1" max="10" [(ngModel)]="sentences" />
      </label>
      <button type="submit" [disabled]="loading()">
        {{ loading() ? 'Rendering...' : 'Render prompt' }}
      </button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @let result = answer();
    @if (result) {
      <section class="panel">
        <p class="answer">{{ result.answer }}</p>
      </section>
    }
  `,
  styles: `
    .answer {
      white-space: pre-wrap;
    }
  `,
})
export class PromptTemplatePage {
  private readonly api = inject(ApiService);

  protected topic = 'vector stores';
  protected audience = 'junior developer';
  protected language = 'English';
  protected sentences = 3;
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly answer = signal<ChatAnswer | null>(null);

  protected send(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.template(this.topic, this.audience, this.language, this.sentences).subscribe({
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
