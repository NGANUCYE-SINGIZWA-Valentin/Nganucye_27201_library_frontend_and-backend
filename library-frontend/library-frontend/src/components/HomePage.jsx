import React from 'react'

function HomePage() {

    const book = "Full Stack web Technology";

    const books = [
        {   
            code:"Web001",
            name:"Full stack web technology",
            author:"Shema",
            price:1000
        },
        {
            code: "SOD001",
            name: "Mastering Software engineering",
            author:'Ines',
            price:1200
        },
        {
            code: "DB001",
            name: "Database management system",
            author:'Ines',
            price:1500
        }
    ]

    const totalBooks = books.length;

    const totalPrice = books.reduce((sum, book) => {
        return sum + book.price;
    }, 0);
    
  return (
    <div>
        <div>
            <h2>Available books</h2>
            <table className="books-table">
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Name</th>
                        <th>Price</th>
                    </tr>
                </thead>
                <tbody>
                    {
                        books.map(book => (
                            <tr key={book.code}>
                                <td>{book.code}</td>
                                <td>{book.name}</td>
                                <td>{book.price}</td>
                            </tr>
                        ))
                    }
                </tbody>
            </table>
            <p className="book-totals">Total books: {totalBooks} | Total price: {totalPrice}</p>
        </div>

<div>



    
</div>


    </div>
  )
}

export default HomePage