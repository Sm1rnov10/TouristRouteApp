<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html"
                encoding="UTF-8"
                indent="yes"/>

    <xsl:template match="/">

        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title>Туристические места - REST API</title>

                <style>
                    * {
                    box-sizing: border-box;
                    }

                    body {
                    margin: 0;
                    font-family: Arial, sans-serif;
                    background: #f5f5f5;
                    color: #333;
                    }

                    header {
                    background: #3CB371;
                    color: white;
                    padding: 22px 35px;
                    text-align: center;
                    }

                    header h1 {
                    margin: 0;
                    font-size: 26px;
                    }

                    nav {
                    margin-top: 16px;
                    display: flex;
                    flex-wrap: wrap;
                    justify-content: center;
                    gap: 12px;
                    }

                    nav a {
                    color: white;
                    text-decoration: none;
                    padding: 8px 14px;
                    border: 1px solid white;
                    border-radius: 5px;
                    }

                    nav a:hover {
                    background: #2E8B57;
                    }

                    main {
                    max-width: 1250px;
                    margin: 30px auto;
                    padding: 0 20px;
                    }

                    .card {
                    background: white;
                    border-radius: 8px;
                    padding: 25px;
                    box-shadow: 0 2px 8px
                    rgba(0, 0, 0, 0.1);
                    }

                    h2 {
                    color: #2E8B57;
                    margin-top: 0;
                    }

                    .info {
                    margin-bottom: 20px;
                    color: #666;
                    }

                    .table-container {
                    overflow-x: auto;
                    }

                    table {
                    width: 100%;
                    border-collapse: collapse;
                    }

                    th {
                    background: #3CB371;
                    color: white;
                    text-align: left;
                    padding: 12px;
                    }

                    td {
                    padding: 12px;
                    border-bottom: 1px solid #ddd;
                    vertical-align: top;
                    }

                    tr:hover {
                    background: #f0fff4;
                    }

                    .button {
                    display: inline-block;
                    padding: 8px 12px;
                    background: #2E8B57;
                    color: white;
                    text-decoration: none;
                    border-radius: 5px;
                    white-space: nowrap;
                    }

                    .button:hover {
                    background: #246b43;
                    }

                    .empty {
                    padding: 20px;
                    text-align: center;
                    color: #777;
                    }

                    footer {
                    margin: 30px 0;
                    text-align: center;
                    color: #888;
                    font-size: 13px;
                    }
                </style>
            </head>

            <body>

                <header>
                    <h1>TouristRouteApp - REST API</h1>

                    <nav>
                        <a href="/">Главная</a>
                        <a href="/places">Управление местами</a>
                        <a href="/routes">Управление маршрутами</a>
                        <a href="/api/places/xml">REST: места</a>
                        <a href="/api/routes/xml">REST: маршруты</a>
                    </nav>
                </header>

                <main>
                    <div class="card">

                        <h2>Туристические места</h2>

                        <p>
                            Всего мест:
                            <strong>
                                <xsl:value-of
                                        select="count(/List/item | /Place)"/>
                            </strong>
                        </p>

                        <div class="table-container">
                            <table>
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Название</th>
                                        <th>Описание</th>
                                        <th>Адрес</th>
                                        <th>Координаты</th>
                                        <th>Категория</th>
                                        <th>Стоимость, руб.</th>
                                        <th>Действие</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    <xsl:for-each select="/List/item | /Place">
                                        <tr>
                                            <td>
                                                <xsl:value-of select="id"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="name"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="description"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="address"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="coordinates"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="category"/>
                                            </td>

                                            <td>
                                                <xsl:value-of select="cost"/>
                                            </td>

                                            <td>
                                                <a class="button"
                                                   href="/api/places/{id}/xml">
                                                    Подробнее
                                                </a>
                                            </td>
                                        </tr>
                                    </xsl:for-each>
                                </tbody>
                            </table>
                        </div>

                        <xsl:if test="count(/List/item | /Place) = 0">
                            <p class="empty">
                                Туристические места не найдены.
                            </p>
                        </xsl:if>

                    </div>
                </main>

            </body>
        </html>

    </xsl:template>

</xsl:stylesheet>
