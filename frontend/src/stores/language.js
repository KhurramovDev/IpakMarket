import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const translations = {
  uz: {
    // Header
    city: "Toshkent",
    catalog: "Katalog",
    searchPlaceholder: "Mahsulotlar bo'ylab izlash...",
    favorites: "Sevimlilar",
    compare: "Taqqoslash",
    cart: "Savatcha",
    profile: "Profil",
    login: "Kirish",
    logout: "Chiqish",
    
    // Home Page
    categories: "Kategoriyalar",
    viewAll: "Barchasi →",
    popularProducts: "Ommabop mahsulotlar",
    popularSubtitle: "Eng ko'p sotib olinganlar",
    new: "Yangi",
    discount: "Chegirma",
    allProductsLink: "Barcha mahsulotlar →",
    specialOffer: "Maxsus taklif",
    installmentTitle: "Turon muddatli to'lov",
    installmentText: "Xohlagan mahsulotni oylik to'lovlarga ajratib sotib oling",
    shopNow: "Xarid qilish",
    
    // Footer
    footerDesc: "IpakMarkt — O'zbekistonning eng yirik va tez rivojlanayotgan internet-do'koni. Biz har doim sifatli va foydali mahsulotlarni taqdim etamiz.",
    buyers: "Xaridorlarga",
    howToOrder: "Qanday buyurtma qilish kerak?",
    deliveryAndPayment: "Yetkazib berish va to'lov",
    returns: "Mahsulotni qaytarish",
    company: "Kompaniya",
    aboutUs: "Biz haqimizda",
    jobs: "Bo'sh ish o'rinlari",
    partnership: "Hamkorlik dasturi",
    oferta: "Ommaviy oferta (Shartnoma)",
    appsAndPayments: "Ilovalar va to'lovlar",
    rightsReserved: "Barcha huquqlar himoyalangan.",
    admin: "Admin",

    // Catalog Page
    home: "Bosh sahifa",
    filters: "Filtrlar",
    price: "Narxi (so'm)",
    minPrice: "Kamida",
    maxPrice: "Ko'pida",
    brands: "Brendlar",
    clearFilters: "Filtrlarni tozalash",
    sorting: "Saralash:",
    sortNew: "Yangi qo'shilganlar",
    sortCheap: "Arzonroq oldin",
    sortExpensive: "Qimmatroq oldin",
    sortPopular: "Ommaboplar",
    notFound: "Hech narsa topilmadi",
    notFoundText: "Qidiruv yoki filtr parametrlarini o'zgartirib ko'ring.",
    allProductsBtn: "Barcha mahsulotlar",
    productsCount: "ta mahsulot",
    searchResults: "Qidiruv natijalari"
  },
  ru: {
    // Header
    city: "Ташкент",
    catalog: "Каталог",
    searchPlaceholder: "Поиск товаров...",
    favorites: "Избранное",
    compare: "Сравнение",
    cart: "Корзина",
    profile: "Профиль",
    login: "Войти",
    logout: "Выйти",
    
    // Home Page
    categories: "Категории",
    viewAll: "Все →",
    popularProducts: "Популярные товары",
    popularSubtitle: "Самые продаваемые",
    new: "Новинки",
    discount: "Скидки",
    allProductsLink: "Все товары →",
    specialOffer: "Специальное предложение",
    installmentTitle: "Рассрочка Turon",
    installmentText: "Покупайте любые товары с оплатой по месяцам",
    shopNow: "Купить сейчас",
    
    // Footer
    footerDesc: "IpakMarkt — крупнейший и быстрорастущий интернет-магазин в Узбекистане. Мы всегда предлагаем качественные и выгодные товары.",
    buyers: "Покупателям",
    howToOrder: "Как сделать заказ?",
    deliveryAndPayment: "Доставка и оплата",
    returns: "Возврат товара",
    company: "Компания",
    aboutUs: "О нас",
    jobs: "Вакансии",
    partnership: "Партнерская программа",
    oferta: "Публичная оферта (Договор)",
    appsAndPayments: "Приложения и платежи",
    rightsReserved: "Все права защищены.",
    admin: "Админ",

    // Catalog Page
    home: "Главная",
    filters: "Фильтры",
    price: "Цена (сум)",
    minPrice: "От",
    maxPrice: "До",
    brands: "Бренды",
    clearFilters: "Сбросить фильтры",
    sorting: "Сортировка:",
    sortNew: "Сначала новые",
    sortCheap: "Сначала дешевые",
    sortExpensive: "Сначала дорогие",
    sortPopular: "Популярные",
    notFound: "Ничего не найдено",
    notFoundText: "Попробуйте изменить параметры поиска или фильтров.",
    allProductsBtn: "Все товары",
    productsCount: "товаров",
    searchResults: "Результаты поиска"
  }
}

export const useLanguageStore = defineStore('language', () => {
  const current = ref(localStorage.getItem('lang') || 'uz')

  function setLanguage(lang) {
    current.value = lang
    localStorage.setItem('lang', lang)
  }

  const isUz = computed(() => current.value === 'uz')
  const isRu = computed(() => current.value === 'ru')

  function t(key) {
    return translations[current.value]?.[key] || translations['uz']?.[key] || key
  }

  return { current, setLanguage, isUz, isRu, t }
})
