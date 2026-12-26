import { useState } from 'react';
import { theoryImageUrl, type TheoryInline } from '../../api';
import TheoryInlines from './TheoryInlines';

// Table in a horizontal scroll box, so wide tables never push the page sideways.
export function TheoryTable({
  head,
  rows,
  course,
}: {
  head: TheoryInline[][];
  rows: TheoryInline[][][];
  course: string;
}) {
  return (
    <div className="theory-table-wrap">
      <table className="theory-table">
        {head.length > 0 && (
          <thead>
            <tr>
              {head.map((cell, i) => (
                <th key={i} scope="col">
                  <TheoryInlines inlines={cell} course={course} />
                </th>
              ))}
            </tr>
          </thead>
        )}
        <tbody>
          {rows.map((row, r) => (
            <tr key={r}>
              {row.map((cell, c) => (
                <td key={c}>
                  <TheoryInlines inlines={cell} course={course} />
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Image from the course's images folder. If the file cannot be loaded, the alt text stands in for it.
export function TheoryImage({ src, alt, course }: { src: string; alt: string; course: string }) {
  const [failed, setFailed] = useState(false);
  const url = theoryImageUrl(course, src);
  if (!url || failed) {
    return alt ? <p className="theory-image-missing">{alt}</p> : null;
  }
  return (
    <figure className="theory-figure">
      <img className="theory-img" src={url} alt={alt} loading="lazy" onError={() => setFailed(true)} />
    </figure>
  );
}
