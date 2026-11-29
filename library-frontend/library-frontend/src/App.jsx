

import './App.css'
import Button from './components/Button'
import Header from './components/Header'
import HomePage from './components/HomePage'
import CourseForThisSemester from './components/CourseForThisSemester'

function App() {

  return (
    <div>
      <div>
         <Header/>
         {/* importing another function to app */}
         <Button/>
         <CourseForThisSemester/>
         <HomePage/>
      </div>
    </div>
  )
}

export default App
