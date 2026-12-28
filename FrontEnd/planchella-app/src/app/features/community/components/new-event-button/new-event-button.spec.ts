import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewEventButton } from './new-event-button';

describe('NewEventButton', () => {
  let component: NewEventButton;
  let fixture: ComponentFixture<NewEventButton>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NewEventButton]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NewEventButton);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should emit create on click', () => {
    spyOn(component.create, 'emit');
    fixture.nativeElement.querySelector('button').click();
    expect(component.create.emit).toHaveBeenCalled();
  });
});
