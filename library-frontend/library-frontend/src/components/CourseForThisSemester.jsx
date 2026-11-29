import React, { useEffect, useState } from 'react'

export default function CourseForThisSemester() {

  const courseFromBackend = [
    {
      code: "INSY001",
      name: "Information System",
      time: "15h - 18h"
    },
    {
      code: "INSY002",
      name: "Database Management System",
      time: "18h - 21h"
    }
  ];

  const [courses, setCourses] = useState([]);

  useEffect(() => {
    setCourses(courseFromBackend);
  }, []);

  return (
    <section className="courses-section">
      <h2>Courses for this semester</h2>
      <div className="course-list">
        {
          courses.map(course => (
            <div className="course-row" key={course.code}>
              <span className="course-code">{course.code}</span>
              <span className="course-name">{course.name}</span>
              <span className="course-time">{course.time}</span>
            </div>
          ))
        }
      </div>
    </section>
  )
}
