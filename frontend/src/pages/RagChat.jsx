import {
  useState
} from "react";

import {
  ragService
} from "../services/ragService";

function RagChat() {

  const [
    question,
    setQuestion
  ] = useState("");

  const [
    messages,
    setMessages
  ] = useState([]);

  const [
    loading,
    setLoading
  ] = useState(false);

  async function handleAsk(event) {

    event.preventDefault();

    const text =
      question.trim();

    if (!text || loading) {
      return;
    }

    setMessages(
      (previous) => [
        ...previous,
        {
          type: "user",
          content: text
        }
      ]
    );

    setQuestion("");

    try {

      setLoading(true);

      const response =
        await ragService.ask(
          text
        );

      const answer =
        response.answer ||
        response.content ||
        "No answer returned.";

      setMessages(
        (previous) => [
          ...previous,
          {
            type: "assistant",
            content: answer
          }
        ]
      );

    } catch (error) {

      setMessages(
        (previous) => [
          ...previous,
          {
            type: "assistant",
            content:
              "Unable to process the RAG request."
          }
        ]
      );

    } finally {

      setLoading(false);

    }
  }

  return (
    <div>

      <div className="page-header">

        <div>

          <h1>
            AI RAG Chat
          </h1>

          <p>
            Ask questions about your
            uploaded documents.
          </p>

        </div>

      </div>

      <div className="chat-container">

        <div className="messages">

          {messages.length === 0 && (

            <div className="empty">

              Ask your first question.

            </div>

          )}

          {messages.map(
            (message, index) => (

              <div
                key={index}
                className={
                  message.type === "user"
                    ? "message user-message"
                    : "message assistant-message"
                }
              >

                <strong>
                  {
                    message.type === "user"
                      ? "You"
                      : "AI"
                  }
                </strong>

                <p>
                  {message.content}
                </p>

              </div>

            )
          )}

          {loading && (

            <div className="message assistant-message">

              <strong>
                AI
              </strong>

              <p>
                Thinking...
              </p>

            </div>

          )}

        </div>

        <form
          className="chat-form"
          onSubmit={handleAsk}
        >

          <input
            value={question}
            onChange={(event) =>
              setQuestion(
                event.target.value
              )
            }
            placeholder="Ask a question..."
            disabled={loading}
          />

          <button
            className="button"
            type="submit"
            disabled={
              loading ||
              !question.trim()
            }
          >
            Ask
          </button>

        </form>

      </div>

    </div>
  );
}

export default RagChat;