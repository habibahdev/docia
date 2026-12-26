import {Component, computed, input, signal} from '@angular/core';
import hljs from 'highlight.js/lib/core';
import java from 'highlight.js/lib/languages/java';

hljs.registerLanguage('java', java);

@Component({
  selector: 'app-code-block',
  template: `
    <button type="button" (click)="copy()">{{copied() ? 'Copié' : 'Copier'}}</button>
    <pre><code class="hljs" [innerHTML]="highlighted()"></code></pre>

  `
})
export class CodeBlock {
  readonly code = input.required<string>();
  readonly copied = signal(false);
  readonly highlighted = computed(() => hljs.highlight(this.code(), {language: 'java'}).value);

  async copy(): Promise<void> {
    await navigator.clipboard.writeText(this.code());
    this.copied.set(true);
    setTimeout(() => this.copied.set(false), 2000);
  }
}
