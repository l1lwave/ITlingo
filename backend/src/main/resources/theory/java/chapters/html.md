[Interview questions](README.md)

# HTML Basics
+ [What is _"HTML"_?](#what-is-html)
+ [What is _"XHTML"_?](#what-is-xhtml)
+ [What is `DOCTYPE` and why is it needed?](#what-is-doctype-and-why-is-it-needed)
+ [What is the `<head>` tag for?](#what-is-the-head-tag-for)
+ [How does `<div>` differ from `<span>`?](#how-does-div-differ-from-span)
+ [How are comments marked in HTML?](#how-are-comments-marked-in-html)
+ [How is the address of the document to navigate to specified?](#how-is-the-address-of-the-document-to-navigate-to-specified)
+ [How do you make a link to an email address?](#how-do-you-make-a-link-to-an-email-address)
+ [What is the `<em>` tag for?](#what-is-the-em-tag-for)
+ [What are the `<ol>`, `<ul>` and `<li>` tags for?](#what-are-the-ol-ul-and-li-tags-for)
+ [What are the `<dl>`, `<dt>` and `<dd>` tags for?](#what-are-the-dl-dt-and-dd-tags-for)
+ [What are the `<tr>`, `<th>` and `<td>` tags for?](#what-are-the-tr-th-and-td-tags-for)
+ [Is it mandatory to write the `alt` attribute in the `<img>` tag?](#is-it-mandatory-to-write-the-alt-attribute-in-the-img-tag)
+ [What letter case is better for writing HTML code?](#what-letter-case-is-better-for-writing-html-code)
+ [What is an "entity (mnemonic)"?](#what-is-an-entity-mnemonic)

## What is _"HTML"_?
__HTML__, HyperText Markup Language - a standardized markup language for documents on the WWW. Currently the relevant version of this language is version 5 - HTML5.

[Back to contents](#html-basics)

## What is _"XHTML"_?
__XHTML__, eXtensible HyperText Markup Language - a stricter variant of HTML that follows all the restrictions of XML and is, in fact, an application of the XML language to the field of hypertext markup.

[Back to contents](#html-basics)

## What is `DOCTYPE` and why is it needed?
The `<!DOCTYPE>` element is used to specify the type of the current document. It is needed so that the browser knows which standard the web page should be interpreted according to.

There are several kinds of `<!DOCTYPE>`, which differ by the version of the language they target:

__HTML 4.01__

+ `<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN"
"http://www.w3.org/TR/html4/strict.dtd">`: strict HTML syntax;

+ `<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">`: transitional HTML syntax;

+ `<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Frameset//EN"
"http://www.w3.org/TR/html4/frameset.dtd">`: HTML with frames.

__HTML 5__

+ `<!DOCTYPE html>`: for all documents.

__XHTML 1.0__

+ `<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">`: strict XHTML syntax;

+ `<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">`: transitional XHTML syntax;

+ `<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Frameset//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-frameset.dtd">`: XHTML with frames.

__XHTML 1.1__

+ `<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.1//EN"
"http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd">`: for all documents.

[Back to contents](#html-basics)

## What is the `<head>` tag for?
The `<head>` tag is used to hold other elements whose purpose is to help the browser work with the data. This container also contains _meta tags_, which are used to store information intended for browsers and search engines. For example, search engine mechanisms read meta tags to get a description of the site, keywords and other data.

The content of the `<head>` tag is not displayed directly on the web page, except for the `<title>` tag, which sets the title of the window.

Inside the `<head>` container the following elements are allowed: `<base>`, `<basefont>`, `<bgsound>`, `<link>`, `<meta>`, `<script>`, `<style>`, `<title>`.

Syntax:

```html
<head>
  ...
</head>
```

Specific attributes:

+ `profile`: specifies the address of the metadata profile.

[Back to contents](#html-basics)

## How does `<div>` differ from `<span>`?
`<div>` is a block element, and `<span>` is an inline element. Therefore `<div>` forms a block from what is placed inside it, starting on a new line, while `<span>` does not break the flow and places its elements in a line. It is also worth noting that, according to the w3c recommendations, an inline tag cannot contain block tags, so `<div>` is usually used for marking up blocks, and `<span>` for fragments of text.

[Back to contents](#html-basics)

## How are comments marked in HTML?
A comment in HTML code is written as follows: `<!-- comment -->`

Comments can be used anywhere on the page except inside the `<title>` tag - they do not work there. Inside the `<style>` tag HTML comments do not work either, since in CSS code is commented in a different way.

[Back to contents](#html-basics)

## How is the address of the document to navigate to specified?
To create links to other documents, the `<a>` tag is used. Depending on whether the `name` or `href` attribute is present, the `<a>` tag creates a link or an anchor. An anchor is a bookmark inside a page that can be specified as the target of a link. When a link pointing to an anchor is used, the browser jumps to the bookmark inside the web page.

Syntax:

+ `<a href="URL">...</a>`
+ `<a name="identifier">...</a>`

Specific attributes:

+ `accesskey`: activates the link with a key combination;
+ `coords`: sets the coordinates of the active area;
+ `download`: offers to download the file specified by the link;
+ `href`: specifies the address of the document to navigate to. The link address can be absolute or relative. Absolute addresses work everywhere, regardless of the site name or web page where the link is written. Relative links, as their name suggests, are built relative to the current document or the site root;
+ `hreflang`: identifies the language of the text the link leads to;
+ `name`: sets the name of an anchor inside the document;
+ `rel`: the relationship between the linked document and the current document;
+ `rev`: the relationship between the current document and the linked document;
+ `shape`: specifies the shape of the active area of a link for images;
+ `tabindex`: defines the order of moving between links when the <kbd>Tab</kbd> key is pressed;
+ `target`: the name of the window or frame into which the browser will load the document;
+ `title`: adds a tooltip to the link text;
+ `type`: specifies the MIME type of the document the link leads to.

[Back to contents](#html-basics)

## How do you make a link to an email address?
Creating a link to an email address is almost the same as a link to a web page. The only difference is that instead of a URL you specify `mailto:"email address"`

```html
<a href="mailto:user@address.net">Write to me!</a>
```

[Back to contents](#html-basics)

## What is the `<em>` tag for?
The `<em>` tag is used to emphasize text. Browsers display such text in italics.

```html
<em>Text</em>
```

[Back to contents](#html-basics)


## What are the `<ol>`, `<ul>` and `<li>` tags for?
The `<ol>`, `<ul>` and `<li>` tags are used to format lists.

+ `<ol>`: a numbered list, i.e. each list item begins with a number or a letter and the numbering increases.
+ `<ul>`: a bulleted list, each item of which begins with a small symbol - a bullet.
+ `<li>`: a single list item. The outer `<ul>` or `<ol>` tag sets the type of the list - bulleted or numbered.

```html
<ol>Numbered list
    <li>first</li>
    <li>second</li>
    <li>third</li>
</ol>

<ul>Bulleted list
    <li>first</li>
    <li>second</li>
    <li>third</li>
</ul>
```

[Back to contents](#html-basics)


## What are the `<dl>`, `<dt>` and `<dd>` tags for?
The `<dl>`, `<dt>` and `<dd>` tags are used to create a definition list.

Each such list begins with a `<dl>` container, which contains the `<dt>` tag that creates a term and the `<dd>` tag that gives the definition of this term. The closing `</dd>` tag is not required, because the next tag signals the end of the previous element. Nevertheless, it is good style to close all tags.

```html
<dl>Definition list
    <dt>Term</dt>
    <dd>Definition</dd>
</dl>
```

[Back to contents](#html-basics)

## What are the `<tr>`, `<th>` and `<td>` tags for?

`<tr>`: serves as a container for creating a table row. Each cell within such a row can be specified with the `<th>` or `<td>` tag.
`<th>`: used to create one header cell of a table.
`<td>`: used to create one cell of a table.

```html
<table>
    <tr>
        <th>Header</td>
    </tr>
    <tr>
        <td>Row</td>
    </tr>
</table>
```

[Back to contents](#html-basics)

## Is it mandatory to write the `alt` attribute in the `<img>` tag?
Yes, it is mandatory.

The `alt` attribute sets alternative text for images. Such text provides textual information about the picture when image loading is disabled in the browser. Since images are loaded after the browser has received information about them, the replacement text appears earlier, and as the image loads the text is replaced by the picture.

```html
<img src="forest.jpg" alt="Forest">
```

[Back to contents](#html-basics)

## What letter case is better for writing HTML code?
It is recommended to write all HTML code in lowercase: this applies to element names, attribute names, attribute values (except text/`CDATA`), selectors, properties and their values (except text).

Not recommended:
```html
<A HREF="/">Home</A>
```

Recommended:
```html
<img src="forest.jpg" alt="Forest">
```

[Back to contents](#html-basics)

## What is an "entity (mnemonic)"?
__Entity (mnemonic)__ is a construction consisting of the symbol `&` and a letter (or numeric code) after it, used to replace characters that are forbidden to use "explicitly" in HTML.

>&num; has the entity `&num;`

[Back to contents](#html-basics)

# Sources
+ [htmlbook](http://htmlbook.ru/html/)
+ [Habrahabr](https://habrahabr.ru/post/143452/)

[Interview questions](README.md)
