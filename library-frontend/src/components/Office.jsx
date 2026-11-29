import { useEffect, useMemo, useState } from "react";
import axios from "axios";

const OFFICES_URL = "http://localhost:8080/api/office";

function getErrorMessage(error, fallback) {
  const responseMessage = error.response?.data;
  return typeof responseMessage === "string" && responseMessage
    ? responseMessage
    : error.message || fallback;
}

export default function Office() {
  const [offices, setOffices] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState("");
  const [deletingOfficeNumber, setDeletingOfficeNumber] = useState(null);

  useEffect(() => {
    async function loadOffices() {
      try {
        const response = await axios.get(OFFICES_URL);
        setOffices(response.data);
      } catch (error) {
        setErrorMessage(getErrorMessage(error, "Could not load offices."));
      } finally {
        setIsLoading(false);
      }
    }

    loadOffices();
  }, []);

  const visibleOffices = useMemo(() => {
    const search = searchTerm.trim().toLowerCase();

    return offices.filter(
      (office) =>
        String(office.officeNumber).toLowerCase().includes(search) ||
        String(office.name ?? "").toLowerCase().includes(search),
    );
  }, [offices, searchTerm]);

  async function deleteOffice(office) {
    if (!window.confirm(`Delete office ${office.officeNumber}?`)) {
      return;
    }

    setErrorMessage("");
    setDeletingOfficeNumber(office.officeNumber);

    try {
      await axios.delete(
        `${OFFICES_URL}/delete/${office.officeNumber}`,
      );
      setOffices((currentOffices) =>
        currentOffices.filter(
          (currentOffice) =>
            currentOffice.officeNumber !== office.officeNumber,
        ),
      );
    } catch (error) {
      setErrorMessage(getErrorMessage(error, "Could not delete the office."));
    } finally {
      setDeletingOfficeNumber(null);
    }
  }

  return (
    <section className="office-page" aria-labelledby="office-heading">
      <header className="office-header">
        <h1 id="office-heading">Available Offices</h1>
      </header>

      <div className="office-toolbar">
        <label className="office-search">
          <span>Search by office name or number:</span>
          <input
            type="search"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
          />
        </label>
      </div>

      {errorMessage && (
        <p className="office-message office-message--error" role="alert">
          {errorMessage}
        </p>
      )}

      <div className="office-table-container">
        <table className="office-table">
          <thead>
            <tr>
              <th scope="col">ID</th>
              <th scope="col">Office number</th>
              <th scope="col">Office name</th>
              <th scope="col">Action</th>
            </tr>
          </thead>
          <tbody>
            {visibleOffices.map((office) => (
              <tr key={office.id}>
                <td className="office-id">{office.id}</td>
                <td>{office.officeNumber}</td>
                <td>{office.name}</td>
                <td>
                  <div className="office-actions">
                    <button
                      className="office-action office-action--delete"
                      type="button"
                      disabled={deletingOfficeNumber !== null}
                      onClick={() => deleteOffice(office)}
                    >
                      {deletingOfficeNumber === office.officeNumber
                        ? "Deleting..."
                        : "Delete"}
                    </button>
                    <button
                      className="office-action office-action--update"
                      type="button"
                      disabled
                      title="Update will be covered in the next class"
                    >
                      Update
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {!isLoading && visibleOffices.length === 0 && (
              <tr>
                <td className="office-empty" colSpan="4">
                  {offices.length === 0
                    ? "No offices are available."
                    : "No offices match your search."}
                </td>
              </tr>
            )}
            {isLoading && (
              <tr>
                <td className="office-empty" colSpan="4">
                  Loading offices...
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
