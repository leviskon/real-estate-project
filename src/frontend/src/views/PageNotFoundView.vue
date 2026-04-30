<template>
    <div style="width: 100%; height: 100vh; position: relative">
        <div class="dcenter">
            <h1>Ошибка 404 - страница не найдена!</h1>
			<p>Страница которую вы запрашиваете, не существует. Возможно она устарела, была удалена, или был введен неверный адрес в адресной строке.</p>
			<a href="/">Вернуться на главную</a>
        </div>
    </div>
</template>

<script>
export default{

}
</script>

<style>
.dcenter{
    position: absolute;
	left: 50%;
	top: 40%;
	transform: translate(-50%, -50%);
	text-align: center;
}
</style>