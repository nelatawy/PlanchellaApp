import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TopSearch } from './top-search';
import { SearchService } from '../../../../shared/services/search.service';

describe('TopSearch', () => {
  let component: TopSearch;
  let fixture: ComponentFixture<TopSearch>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopSearch],
      providers: [
        {
          provide: SearchService,
          useValue: {
            searchCommunities: () => Promise.resolve([]),
            searchEvents: () => Promise.resolve([]),
          },
        },
      ],
    })
    .compileComponents();

    fixture = TestBed.createComponent(TopSearch);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
