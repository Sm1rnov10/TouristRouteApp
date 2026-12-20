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
                <title>Места маршрута - REST API</title>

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
                    max-width: 1200px;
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

                    .summary {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 15px;
                    margin: 20px 0;
                    }

                    .summary-item {
                    padding: 15px 20px;
                    background: #f0fff4;
                    border: 1px solid #ccebd8;
                    border-radius: 6px;
                    }

                    .summary-item strong {
                    color: #2E8B57;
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
                    padding: 14px;
                    text-align: left;
                    }

                    td {
                    padding: 14px;
                    border-bottom: 1px solid #ddd;
                    vertical-align: middle;
                    }

                    tr:hover {
                    background: #f0fff4;
                    }

                    .order {
                    font-weight: bold;
                    color: #2E8B57;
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

                    .back-button {
                    display: inline-block;
                    margin-top: 20px;
                    padding: 10px 16px;
                    background: #3CB371;
                    color: white;
                    border-radius: 5px;
                    text-decoration: none;
                    }

                    .back-button:hover {
                    background: #2E8B57;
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

                        <h2>Туристические места маршрута</h2>

                        <xsl:if test="count(/List/item) > 0">
                            <p>
                                Маршрут №
                                <strong>
                                    <xsl:value-of
                                            select="/List/item[1]/routeId"/>
                                </strong>
                            </p>
                        </xsl:if>

                        <div class="summary">

                            <div class="summary-item">
                                Количество мест:
                                <strong>
                                    <xsl:value-of
                                            select="count(/List/item)"/>
                                </strong>
                            </div>

                            <div class="summary-item">
                                Общая продолжительность:
                                <strong>
                                    <xsl:value-of
                                            select="sum(/List/item/visitDurationMinutes)"/>
                                </strong>
                                мин.
                            </div>

                        </div>

                        <div class="table-container">

                            <table>

                                <thead>
                                    <tr>
                                        <th>Порядок</th>
                                        <th>ID места</th>
                                        <th>Название</th>
                                        <th>Время посещения</th>
                                        <th>Действие</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    <xsl:for-each select="/List/item">

                                        <xsl:sort
                                                select="visitOrder"
                                                data-type="number"
                                                order="ascending"/>

                                        <tr>

                                            <td class="order">
                                                <xsl:value-of
                                                        select="visitOrder"/>
                                            </td>

                                            <td>
                                                <xsl:value-of
                                                        select="placeId"/>
                                            </td>

                                            <td>
                                                <xsl:value-of
                                                        select="name"/>
                                            </td>

                                            <td>
                                                <xsl:value-of
                                                        select="visitDurationMinutes"/>
                                                мин.
                                            </td>

                                            <td>
                                                <a class="button"
                                                   href="/api/places/{placeId}/xml">
                                                    Подробнее о месте
                                                </a>
                                            </td>

                                        </tr>

                                    </xsl:for-each>

                                    <xsl:if test="count(/List/item) = 0">
                                        <tr>
                                            <td colspan="5" class="empty">
                                                В маршруте пока нет
                                                туристических мест.
                                            </td>
                                        </tr>
                                    </xsl:if>

                                </tbody>

                            </table>

                        </div>

                        <xsl:if test="count(/List/item) > 0">
                            <a class="back-button"
                               href="/api/routes/{/List/item[1]/routeId}/xml">
                                Вернуться к маршруту
                            </a>
                        </xsl:if>

                        <a class="back-button"
                           href="/api/routes/xml">
                            Все маршруты
                        </a>

                    </div>

                </main>

            </body>
        </html>

    </xsl:template>

</xsl:stylesheet>