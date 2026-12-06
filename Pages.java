package com.devisri.sms;

import java.util.List;

/** Builds the HTML pages sent to the browser. */
public final class Pages {

    private Pages() {
    }

    /** Escapes text so user input cannot inject HTML. */
    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String layout(String title, String body) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>%s</title>
                  <style>
                    body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f8; color: #1a1a1a; }
                    header { background: #1f3a5f; color: #fff; padding: 16px 32px; }
                    header a { color: #fff; text-decoration: none; font-size: 20px; font-weight: bold; }
                    main { max-width: 960px; margin: 24px auto; padding: 0 16px; }
                    .card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 3px rgba(0,0,0,.12); }
                    table { width: 100%%; border-collapse: collapse; }
                    th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid #e3e6ea; font-size: 14px; }
                    th { background: #eef1f5; }
                    .bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
                    input, select { padding: 8px; border: 1px solid #c4cad2; border-radius: 4px; font-size: 14px; }
                    .btn { display: inline-block; padding: 8px 14px; border: none; border-radius: 4px; background: #1f3a5f;
                           color: #fff; font-size: 14px; cursor: pointer; text-decoration: none; }
                    .btn.danger { background: #b3261e; }
                    .btn.light { background: #e3e6ea; color: #1a1a1a; }
                    form.inline { display: inline; }
                    label { display: block; margin: 12px 0 4px; font-weight: bold; font-size: 14px; }
                    .field input, .field select { width: 100%%; box-sizing: border-box; }
                    .error { background: #fdecea; color: #b3261e; padding: 10px; border-radius: 4px; margin-bottom: 12px; }
                    .empty { color: #666; padding: 16px 0; }
                  </style>
                </head>
                <body>
                  <header><a href="/">Student Management System</a></header>
                  <main>%s</main>
                </body>
                </html>
                """.formatted(esc(title), body);
    }

    public static String list(List<Student> students, String search) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\">");
        sb.append("<form class=\"bar\" method=\"get\" action=\"/\">")
          .append("<input type=\"text\" name=\"q\" placeholder=\"Search by name, roll no or department\" size=\"36\" value=\"")
          .append(esc(search)).append("\">")
          .append("<button class=\"btn\" type=\"submit\">Search</button>")
          .append("<a class=\"btn light\" href=\"/\">Clear</a>")
          .append("<a class=\"btn\" href=\"/add\">+ Add Student</a>")
          .append("</form>");

        if (students.isEmpty()) {
            sb.append("<p class=\"empty\">No students found.</p>");
        } else {
            sb.append("<table><tr><th>Roll No</th><th>Name</th><th>Email</th><th>Department</th>")
              .append("<th>Year</th><th>Phone</th><th>Actions</th></tr>");
            for (Student s : students) {
                sb.append("<tr>")
                  .append("<td>").append(esc(s.rollNo())).append("</td>")
                  .append("<td>").append(esc(s.name())).append("</td>")
                  .append("<td>").append(esc(s.email())).append("</td>")
                  .append("<td>").append(esc(s.department())).append("</td>")
                  .append("<td>").append(s.year()).append("</td>")
                  .append("<td>").append(esc(s.phone())).append("</td>")
                  .append("<td>")
                  .append("<a class=\"btn light\" href=\"/edit?id=").append(s.id()).append("\">Edit</a> ")
                  .append("<form class=\"inline\" method=\"post\" action=\"/delete\" ")
                  .append("onsubmit=\"return confirm('Delete this student?')\">")
                  .append("<input type=\"hidden\" name=\"id\" value=\"").append(s.id()).append("\">")
                  .append("<button class=\"btn danger\" type=\"submit\">Delete</button></form>")
                  .append("</td></tr>");
            }
            sb.append("</table>");
            sb.append("<p class=\"empty\">Total: ").append(students.size()).append(" student(s)</p>");
        }
        sb.append("</div>");
        return layout("Students", sb.toString());
    }

    /** Add / edit form. Pass student = null for a blank "add" form. */
    public static String form(Student student, String error) {
        boolean editing = student != null && student.id() > 0;
        String action = editing ? "/edit" : "/add";
        String heading = editing ? "Edit Student" : "Add Student";

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h2>").append(heading).append("</h2>");
        if (error != null) {
            sb.append("<div class=\"error\">").append(esc(error)).append("</div>");
        }
        sb.append("<form method=\"post\" action=\"").append(action).append("\">");
        if (editing) {
            sb.append("<input type=\"hidden\" name=\"id\" value=\"").append(student.id()).append("\">");
        }
        sb.append(field("Roll No", "rollNo", student == null ? "" : student.rollNo(), true));
        sb.append(field("Name", "name", student == null ? "" : student.name(), true));
        sb.append(field("Email", "email", student == null ? "" : student.email(), false));
        sb.append(field("Department", "department", student == null ? "" : student.department(), false));

        int year = student == null || student.year() == 0 ? 1 : student.year();
        sb.append("<div class=\"field\"><label for=\"year\">Year</label><select id=\"year\" name=\"year\">");
        for (int y = 1; y <= 4; y++) {
            sb.append("<option value=\"").append(y).append("\"").append(y == year ? " selected" : "")
              .append(">").append(y).append("</option>");
        }
        sb.append("</select></div>");

        sb.append(field("Phone", "phone", student == null ? "" : student.phone(), false));
        sb.append("<p><button class=\"btn\" type=\"submit\">Save</button> ")
          .append("<a class=\"btn light\" href=\"/\">Cancel</a></p>");
        sb.append("</form></div>");
        return layout(heading, sb.toString());
    }

    private static String field(String label, String name, String value, boolean required) {
        return "<div class=\"field\"><label for=\"" + name + "\">" + label + "</label>"
                + "<input type=\"text\" id=\"" + name + "\" name=\"" + name + "\" value=\"" + esc(value) + "\""
                + (required ? " required" : "") + "></div>";
    }

    public static String message(String text) {
        return layout("Message", "<div class=\"card\"><p>" + esc(text)
                + "</p><a class=\"btn\" href=\"/\">Back to list</a></div>");
    }
}
