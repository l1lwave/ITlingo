[Interview questions](README.md)

# CSS Basics
+ [What is _"CSS"_?](#what-is-css)
+ [How are comments marked in CSS?](#how-are-comments-marked-in-css)
+ [What is a _"selector"_?](#what-is-a-selector)
+ [List the main types of selectors.](#list-the-main-types-of-selectors)
+ [What is a pseudo-class?](#what-is-a-pseudo-class)
+ [What attribute selectors exist?](#what-attribute-selectors-exist)
+ [What is the difference between `#my` and `.my`?](#what-is-the-difference-between-my-and-my)
+ [What is the difference between `margin` and `padding`?](#what-is-the-difference-between-margin-and-padding)
+ [What is the difference between the values `0` and `auto` in the `margin` property?](#what-is-the-difference-between-the-values-0-and-auto-in-the-margin-property)
+ [Which property sets the background color?](#which-property-sets-the-background-color)
+ [How do you remove the underline from all links on a page?](#how-do-you-remove-the-underline-from-all-links-on-a-page)
+ [What is the `clear` property used for?](#what-is-the-clear-property-used-for)
+ [How do you make the text bold in all `<p>` elements?](#how-do-you-make-the-text-bold-in-all-p-elements)
+ [How do you set a red color for all elements that have the class `red`?](#how-do-you-set-a-red-color-for-all-elements-that-have-the-class-red)

## What is _"CSS"_?
__CSS, Cascading Style Sheets__ - a formal language for describing the appearance of a document written in a markup language. It is applied to the elements of a web page to control their look and position.

The main goal of CSS was to separate the description of the logical structure of a web page, which is done with HTML or other markup languages, from the description of its appearance, which is done with CSS.

[Back to contents](#css-basics)

## How are comments marked in CSS?
To mark text as a comment, the construction `/* ... */` is used.

[Back to contents](#css-basics)

## What is a _"selector"_?
__A selector__ is a rule that determines which elements of an HTML document are chosen so that certain styles can be applied to them.

```css
p {
text-align: center;
font-size: 20px;
}
/* p is the selector, text-align and font-size are properties, and center and 20px are values. */
```

[Back to contents](#css-basics)

## List the main types of selectors.

+ __`*` selector__ - selects all elements;
+ __element selector__ - selects all elements in the HTML document that have the given tag (for example: `div`);
+ __class selector__ - selects all elements in the HTML document that have the given class (for example: `.center`);
+ __ID selector__ - selects the element in the HTML document that has the given id (for example: `#footer`);
+ __pseudo-class selectors__ - select all elements in the HTML document that match the given pseudo-class (for example: `p:first-of-type`);
+ __attribute selectors__ - select elements depending on the given attribute of the element or its value (for example: `[href*="youtube"]`).

[Back to contents](#css-basics)

## What is a pseudo-class?
A pseudo-class defines the dynamic state of an element, which changes because of the user's actions, or it matches the current position in the document tree. Unlike a real class, a pseudo-class is not written explicitly in HTML; in CSS it is written with `:` directly after the selector.

The best-known pseudo-classes:

+ `:link` applies to unvisited links;
+ `:visited` applies to visited links;
+ `:hover` applies when the mouse cursor is over the element, but does not activate it;
+ `:active` applies when the element is being activated;
+ `:focus` applies to an element when it receives focus;
+ `:first-child` applies to the first child element of the selector that is located in the document tree.

```css
a.snowman:link {
    color: blue;
}
a.snowman:visited {
    color: purple;
}
a.snowman:active {
    color: red;
}
a.snowman:hover {
    text-decoration: none;
    color: blue;
    background-color: yellow;
}
```

[Back to contents](#css-basics)

## What attribute selectors exist?
+ __`[attribute]`__ - all elements that have the specified `attribute`;
+ __`[attribute=value]`__ - all elements that have an `attribute` whose value is equal to `"value"`;
+ __`[attribute^=value]`__ - all elements that have an `attribute` whose value starts with `value`;
+ __`[attribute|=value]`__ - all elements that have an `attribute` whose value is equal to `value` or starts with `value` followed by a hyphen, as in `value-*` (`value` with a mandatory hyphen, followed by the rest of the value);
+ __`[attribute$=value]`__ - all elements that have an `attribute` whose value ends with `value`;
+ __`[attribute*=value]`__ - all elements that have an `attribute` whose value contains the substring `value`;
+ __`[attribute~=value]`__ - all elements that have an `attribute` whose value contains `value` as one of the space-separated values.

[Back to contents](#css-basics)

## What is the difference between `#my` and `.my`?
`#my` is an ID selector, and `.my` is a class selector.

[Back to contents](#css-basics)

## What is the difference between `margin` and `padding`?
`margin` is the outer spacing, and `padding` is the inner spacing.

[Back to contents](#css-basics)

## What is the difference between the values `0` and `auto` in the `margin` property?
For vertical margins, `auto` always means `0`. For horizontal margins, `auto` means `0` only when the `width` property is also `auto`.

[Back to contents](#css-basics)

## Which property sets the background color?
The background color is set by the `background-color` property.

[Back to contents](#css-basics)

## How do you remove the underline from all links on a page?
```css
a {
    text-decoration: none;
}
```

[Back to contents](#css-basics)

## What is the `clear` property used for?
`clear` specifies on which side of an element other floating elements are not allowed to float.

[Back to contents](#css-basics)

## How do you make the text bold in all `<p>` elements?
```css
p {
    font-weight: bold;
}
```

[Back to contents](#css-basics)

## How do you set a red color for all elements that have the class `red`?
```css
.red {
    color: red;
}
```

[Back to contents](#css-basics)

# Sources
+ [myway-blog.ru](http://myway-blog.ru/interview-frontend-web-programmer/)
+ [htmlbook.ru](http://stepbystep.htmlbook.ru/?id=43)
+ [itchief.ru](https://itchief.ru/lessons/html-and-css/css-selectors)

[Interview questions](README.md)
