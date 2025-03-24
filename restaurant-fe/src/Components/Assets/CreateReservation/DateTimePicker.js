import React, { useState } from 'react';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';

const DateTimePicker = ({ onDateChange }) => {
  const [selectedDate, setSelectedDate] = useState(new Date());

  const handleChange = (date) => {
    setSelectedDate(date);
    onDateChange(date); // Pass the selected date back to the parent
  };

  return (
    <div>
      <h3>Select Reservation Date and Time:</h3>
      <DatePicker
        selected={selectedDate}
        onChange={handleChange}
        showTimeSelect
        timeFormat="HH:mm"
        timeIntervals={15}
        dateFormat="MMMM d, yyyy h:mm aa"
        minDate={new Date()} // Prevent selecting past dates
        className="custom-datepicker"
      />
    </div>
  );
};

export default DateTimePicker;
