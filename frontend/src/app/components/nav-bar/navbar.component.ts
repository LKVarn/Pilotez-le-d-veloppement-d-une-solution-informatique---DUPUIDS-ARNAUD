import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  QueryList,
  SimpleChanges,
  ViewChild,
  ViewChildren,
  afterNextRender,
  inject,
  Injector,
} from '@angular/core';
import { NgFor, NgIf } from '@angular/common';

export interface NavBarItem {
  id: string;
  label: string;
  route?: string;
}

@Component({
  selector: 'app-nav-bar',
  standalone: true,
  imports: [NgFor, NgIf],
  templateUrl: './nav-bar.component.html',
  styleUrl: './nav-bar.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NavBarComponent implements AfterViewInit, OnChanges, OnDestroy {
  private readonly injector = inject(Injector);

  @Input() items: NavBarItem[] = [
    { id: 'tous', label: 'Tous', route: '/pages/tous' },
    { id: 'actifs', label: 'Actifs', route: '/pages/actifs' },
    { id: 'expire', label: 'Expiré', route: '/pages/expire' },
  ];

  @Input() activeId = 'actifs';
  @Input() slidingIndicator = true;

  @Output() activeIdChange = new EventEmitter<string>();
  @Output() navigate = new EventEmitter<NavBarItem>();

  @ViewChild('navRef') private navRef?: ElementRef<HTMLElement>;
  @ViewChild('indicatorRef') private indicatorRef?: ElementRef<HTMLElement>;
  @ViewChildren('itemBtn') private itemButtons?: QueryList<ElementRef<HTMLButtonElement>>;

  private resizeObserver?: ResizeObserver;
  private hasInitialized = false;

  ngAfterViewInit(): void {
    this.hasInitialized = true;
    this.scheduleIndicatorUpdate(true);

    if (typeof ResizeObserver !== 'undefined' && this.navRef?.nativeElement) {
      this.resizeObserver = new ResizeObserver(() => {
        this.scheduleIndicatorUpdate(true);
      });
      this.resizeObserver.observe(this.navRef.nativeElement);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.hasInitialized) {
      return;
    }

    if (changes['activeId'] || changes['items'] || changes['slidingIndicator']) {
      this.scheduleIndicatorUpdate(false);
    }
  }

  ngOnDestroy(): void {
    this.resizeObserver?.disconnect();
  }

  trackById(_index: number, item: NavBarItem): string {
    return item.id;
  }

  selectItem(item: NavBarItem): void {
    if (this.activeId !== item.id) {
      this.activeId = item.id;
      this.activeIdChange.emit(item.id);
    }
    this.navigate.emit(item);
    this.scheduleIndicatorUpdate(false);
  }

  private scheduleIndicatorUpdate(instant: boolean): void {
    afterNextRender(
      () => {
        this.updateIndicator(instant);
      },
      { injector: this.injector }
    );
  }

  private updateIndicator(instant: boolean): void {
    const indicator = this.indicatorRef?.nativeElement;
    const buttons = this.itemButtons?.toArray();

    if (!this.slidingIndicator || !indicator || !buttons?.length) {
      return;
    }

    const activeIndex = this.items.findIndex((item) => item.id === this.activeId);
    const targetBtn = buttons[activeIndex >= 0 ? activeIndex : 0]?.nativeElement;

    if (!targetBtn) {
      return;
    }

    if (instant) {
      const previousTransition = indicator.style.transition;
      indicator.style.transition = 'none';
      indicator.style.width = `${targetBtn.offsetWidth}px`;
      indicator.style.transform = `translateX(${targetBtn.offsetLeft}px)`;
      void indicator.offsetWidth;
      indicator.style.transition = previousTransition;
      return;
    }

    indicator.style.width = `${targetBtn.offsetWidth}px`;
    indicator.style.transform = `translateX(${targetBtn.offsetLeft}px)`;
  }
}