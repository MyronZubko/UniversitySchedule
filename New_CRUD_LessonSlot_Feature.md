#### New CRUD LessonSlot Feature
### Description

The LessonSlot provides convenient methods for managing lesson times.
Students and teachers can view their schedules in numbered time slots with specific start and end times.
The administrator is responsible for creating, updating, and deleting lesson slots.
Staff can use lesson slots when creating or updating the schedule.

#### User Stories
### Student
#### User Story

- As a student, I would like to view lesson times in a convenient format - using numbered slots with specific start and end times.

#### Preconditions:

- The student must be able to view their schedule displayed in lesson slots.

#### Student Acceptance Criteria

- When the student searches their schedule, each lesson is displayed within a clear and convenient lesson slot.

#### Postconditions

- The student sees an updated, slot-based schedule that helps with time management.

#### Priority

- High - improves clarity and daily planning for students.

#### Dependencies

- LessonSlot entity must be created and properly linked to the schedule.

- Schedule view component must support slot rendering.

#### Product Details

- Platform: Web application

- UI should display slot number for each lesson.


### Teacher
#### User Story

- As a teacher, I would like to view lesson times in a structured format using numbered slots, so that I can better manage my teaching schedule.

#### Preconditions

- The teacher must have access to their personal schedule displayed in lesson slots.

#### Acceptance Criteria

- When the teacher views their schedule, each lesson is shown in a lesson slot.

- The slots should be consistent across all views to avoid confusion and prevent scheduling conflicts.

#### Postconditions

- The teacher can clearly understand their teaching hours and avoid time overlaps.

#### Priority

- High - critical for time coordination and conflict prevention.

#### Dependencies

- LessonSlot entity must exist and be included in the teacher's schedule model/view.

- Backend filtering and frontend rendering must support lesson slot data.

#### Product Details

- Platform: Web application

- UI must render slots in an intuitive, time-based order.

### Adminostrator
#### User Story

- As an administrator, I want to create, update, and delete lesson slots with specific start and end times, so that I can manage the schedule structure and prevent time conflicts in the timetable.

#### Preconditions

- Administrator has access to a panel or interface for managing lesson slots.

- Authentication and authorization for admin role are in place.

#### Acceptance Criteria

- Administrator can create a lesson slot by specifying a slot number, start time, and end time.

- Slot times must not overlap with existing slots.

- Administrator can update existing slots and delete unused ones.

- System prevents duplicate or overlapping slots.

- Created slots are available for use when building schedules for students and teachers.

#### Postconditions

- Lesson slots are saved and available for assignment to lessons in the schedule.

- Any change in slots reflects across all affected schedules (students, teachers).

####Priority

- High - foundational for schedule management and time coordination.

#### Dependencies

- LessonSlot entity must be implemented in the backend with validation logic (no overlap, required fields).

- Schedule module must rely on slots instead of hardcoded time values.

#### Product Details

- Platform: Web application (admin section)

- Affected Module: Schedule Management  Lesson Slot Management

- Fields per slot: slot number (e.g., 1), start time (e.g., 08:30), end time (e.g., 10:00)

- Admin can perform CRUD operations

- Validation: no overlaps, required fields, correct time format