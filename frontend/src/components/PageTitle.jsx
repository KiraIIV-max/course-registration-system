export default function PageTitle({ title, description, action }) {
  return (
    <div className="page-title-row">
      <div>
        <h1>{title}</h1>
        {description ? <p>{description}</p> : null}
      </div>
      {action ? <div>{action}</div> : null}
    </div>
  );
}
