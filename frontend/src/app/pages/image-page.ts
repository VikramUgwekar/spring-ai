import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { GeneratedImage } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-image-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="image" />

    <form class="panel" (ngSubmit)="generate()">
      <label>
        Prompt
        <textarea name="prompt" rows="3" [(ngModel)]="prompt" required></textarea>
      </label>
      <label>
        Size
        <select name="size" [(ngModel)]="size">
          <option value="1024x1024">1024x1024</option>
          <option value="1024x1536">1024x1536</option>
          <option value="1536x1024">1536x1024</option>
        </select>
      </label>
      <button type="submit" [disabled]="loading()">
        {{ loading() ? 'Generating...' : 'Generate' }}
      </button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @if (imageSource()) {
      <section class="panel">
        <img [src]="imageSource()" alt="Generated image" />
      </section>
    }
  `,
  styles: `
    img {
      border-radius: 12px;
      max-width: 100%;
    }
  `,
})
export class ImagePage {
  private readonly api = inject(ApiService);

  protected prompt = 'A friendly robot reading a Spring framework book, flat illustration';
  protected size = '1024x1024';
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly imageSource = signal<string | null>(null);

  protected generate(): void {
    this.loading.set(true);
    this.error.set(null);
    this.imageSource.set(null);
    this.api.generateImage(this.prompt, this.size).subscribe({
      next: (image) => {
        this.imageSource.set(toSource(image));
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }
}

function toSource(image: GeneratedImage): string | null {
  if (image.url) {
    return image.url;
  }
  return image.b64Json ? `data:image/png;base64,${image.b64Json}` : null;
}
